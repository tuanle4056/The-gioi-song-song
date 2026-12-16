import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import javax.microedition.rms.RecordStore;

/**
 * Canvas chính: vòng lặp, phím, màn hình (Tiêu đề, Bản đồ, Hội thoại, Chiến đấu, Trạng thái, Game Over, Kết).
 * Kích thước lấy từ getWidth()/getHeight() nên chạy được cả ngang (320x240) lẫn dọc (240x320).
 */
public class Game extends GameCanvas implements Runnable {
    private static final int TITLE = 0, MAP = 1, BATTLE = 2, MENU = 3, OVER = 4, CUT = 5, END = 6;
    private static final int K_UP = 1, K_DOWN = 2, K_LEFT = 4, K_RIGHT = 8, K_OK = 16, K_MENU = 32, K_BACK = 64;
    private static final int TS = 16;
    private static final int B_MENU = 0, B_MSG = 1, B_HELP = 2;
    private static final int N_SAME = 0, N_NEXT = 1, N_ROUND = 2, N_EXIT = 3, N_LOSE = 4;
    private static final int TL = Graphics.TOP | Graphics.LEFT;

    private static final String[] HNAME = {"GVCN", "Hiệu trưởng", "Bạn học", "Cảnh sát"};
    private static final String[] HDESC = {
        "hồi 35% HP cho cả đội.",
        "kết giới, quái gây nửa sát thương trong 3 lượt.",
        "lao vào đánh trợ, gây sát thương.",
        "hú còi, quái bị choáng 1 lượt."
    };
    private static final int[] BODY = {0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA, 0x884444, 0x333333};
    private static final int[] HAIR = {0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111, 0x442200, 0xAA2222};

    private final Main midlet;
    private Thread thread;
    private volatile boolean running;
    private volatile int held, pressed;

    private int w, h, tick;
    private int state = TITLE;
    private Font font, big;

    // trạng thái game
    private Hero tuan, hoa;
    private boolean hoaIn, love, hasSave;
    private int gold, potions, st, trainWins, helpers;
    private int px, py, pdir;
    private WorldMap[] maps = new WorldMap[6];
    private WorldMap map;
    private int moveCd, tSel, menuSel;
    private String toastMsg = "";
    private int toastTime;

    // hội thoại
    private String[] script;
    private int sp, cutReturn, cutBg, flashT;
    private String cutName = "", cutText = "";

    // chiến đấu
    private Monster foe;
    private int battleNext = -1;
    private int bPhase, bNext, bSel, bActor, bUsed, bShield, bHelpSel;
    private String bMsg = "";

    public Game(Main midlet) {
        super(false);
        this.midlet = midlet;
        setFullScreenMode(true);
        w = getWidth();
        h = getHeight();
        font = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        big = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE);
        hasSave = checkSave();
    }

    protected void sizeChanged(int ww, int hh) {
        w = ww;
        h = hh;
    }

    // ================================================================ vòng lặp

    public void start() {
        if (running) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void stop() {
        running = false;
    }

    public void run() {
        long last = System.currentTimeMillis();
        while (running) {
            long now = System.currentTimeMillis();
            int dt = (int) (now - last);
            last = now;
            update(dt);
            render();
            long spent = System.currentTimeMillis() - now;
            if (spent < 40) {
                try {
                    Thread.sleep(40 - spent);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    // ================================================================ phím

    protected synchronized void keyPressed(int kc) {
        int b = bit(kc);
        held |= b;
        pressed |= b;
    }

    protected synchronized void keyReleased(int kc) {
        held &= ~bit(kc);
    }

    protected void hideNotify() {
        held = 0;
    }

    private synchronized int takePressed() {
        int v = pressed;
        pressed = 0;
        return v;
    }

    private int bit(int kc) {
        switch (kc) {
            case 'w': case 'W': return K_UP;
            case 's': case 'S': return K_DOWN;
            case 'a': case 'A': return K_LEFT;
            case 'd': case 'D': return K_RIGHT;
            case 'e': case 'E': case ' ': case 10: case 13: return K_OK;
            case 'i': case 'I': case -6: return K_MENU;
            case 'q': case 'Q': case -7: return K_BACK;
        }
        int ga;
        try {
            ga = getGameAction(kc);
        } catch (IllegalArgumentException e) {
            return 0;
        }
        switch (ga) {
            case UP: return K_UP;
            case DOWN: return K_DOWN;
            case LEFT: return K_LEFT;
            case RIGHT: return K_RIGHT;
            case FIRE: return K_OK;
        }
        return 0;
    }

    // ================================================================ tiện ích

    private WorldMap getMap(int id) {
        if (maps[id] == null) maps[id] = WorldMap.create(id);
        return maps[id];
    }

    private void toast(String s) {
        toastMsg = s;
        toastTime = 2400;
    }

    private void warp(int id, int x, int y) {
        map = getMap(id);
        px = x;
        py = y;
        moveCd = 200;
    }

    private static String[] parts(String s) {
        int n = 1;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ':') n++;
        String[] r = new String[n];
        int k = 0, from = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || s.charAt(i) == ':') {
                r[k++] = s.substring(from, i);
                from = i + 1;
            }
        }
        return r;
    }

    private static int toInt(String s) {
        return Integer.parseInt(s);
    }

    private static int clamp(int v, int lo, int hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }

    private int partySize() {
        return hoaIn ? 2 : 1;
    }

    private void healParty(int pct) {
        tuan.hp = Math.min(tuan.maxHp, tuan.hp + tuan.maxHp * pct / 100);
        tuan.mp = Math.min(tuan.maxMp, tuan.mp + tuan.maxMp * pct / 100);
        if (hoaIn) {
            hoa.hp = Math.min(hoa.maxHp, hoa.hp + hoa.maxHp * pct / 100);
            hoa.mp = Math.min(hoa.maxMp, hoa.mp + hoa.maxMp * pct / 100);
        }
    }

    private String objective() {
        switch (st) {
            case 1: return "Nói chuyện với Hoa ở sân trường.";
            case 2: return "Luyện tập ở Bãi luyện tập (" + trainWins + "/8 trận thắng).";
            case 3: return "Đi dọc con đê về phía đông.";
            case 4: return "Đạt Lv" + Story.LAIR_LV + " rồi vào Cổng Hang (cuối Rừng Quỷ).";
            case 11: return "Đi về phía Hoa.";
        }
        if (st >= 5 && st <= 10) return "Tiến sâu vào hang, tới Ải thứ tư.";
        return "";
    }

    // ================================================================ cập nhật

    private void update(int dt) {
        tick = (tick + dt) % 1000000;
        if (toastTime > 0) toastTime -= dt;
        int pr = takePressed();
        switch (state) {
            case TITLE: updateTitle(pr); break;
            case MAP: updateMap(dt, pr); break;
            case MENU: updateMenu(pr); break;
            case BATTLE: updateBattle(pr); break;
            case CUT:
                if (flashT > 0) flashT -= dt;
                if ((pr & K_OK) != 0) nextLine();
                break;
            case OVER:
                if ((pr & K_OK) != 0) revive();
                break;
            case END:
                if ((pr & K_OK) != 0) {
                    hasSave = checkSave();
                    state = TITLE;
                }
                break;
        }
    }

    private void updateTitle(int pr) {
        int n = hasSave ? 2 : 1;
        if ((pr & K_UP) != 0) tSel = (tSel + n - 1) % n;
        if ((pr & K_DOWN) != 0) tSel = (tSel + 1) % n;
        if ((pr & K_OK) != 0) {
            if (tSel == 0) newGame();
            else loadGame();
        } else if ((pr & K_BACK) != 0) {
            running = false;
            midlet.quit();
        }
    }

    private void newGame() {
        tuan = Hero.tuan();
        hoa = null;
        hoaIn = false;
        love = false;
        gold = 20;
        potions = 3;
        st = 0;
        trainWins = 0;
        helpers = 0;
        pdir = 3;
        warp(0, 7, 6);
        state = MAP;
        runScript(Story.S_PROLOGUE, MAP);
    }

    private void updateMap(int dt, int pr) {
        if ((pr & K_MENU) != 0) {
            state = MENU;
            menuSel = 0;
            return;
        }
        if ((pr & K_OK) != 0) {
            int fx = px + (pdir == 2 ? -1 : (pdir == 3 ? 1 : 0));
            int fy = py + (pdir == 0 ? -1 : (pdir == 1 ? 1 : 0));
            int n = npcAt(fx, fy);
            if (n >= 0 && Story.NPC[n][6] >= 0) {
                runScript(Story.NPC[n][6], MAP);
                return;
            }
            interact();
        }
        moveCd -= dt;
        if (moveCd < 0) moveCd = 0;
        if (moveCd == 0) {
            int hd = held;
            int dx = 0, dy = 0;
            if ((hd & K_UP) != 0) { dy = -1; pdir = 0; }
            else if ((hd & K_DOWN) != 0) { dy = 1; pdir = 1; }
            else if ((hd & K_LEFT) != 0) { dx = -1; pdir = 2; }
            else if ((hd & K_RIGHT) != 0) { dx = 1; pdir = 3; }
            if (dx != 0 || dy != 0) {
                tryMove(dx, dy);
                moveCd = 130;
            }
        }
    }

    private boolean npcVisible(int i) {
        int[] n = Story.NPC[i];
        return n[0] == map.id && st >= n[4] && st <= n[5];
    }

    private int npcAt(int x, int y) {
        for (int i = 0; i < Story.NPC.length; i++) {
            if (npcVisible(i) && Story.NPC[i][1] == x && Story.NPC[i][2] == y) return i;
        }
        return -1;
    }

    private void tryMove(int dx, int dy) {
        int nx = px + dx, ny = py + dy;
        if (map.blocked(nx, ny) || npcAt(nx, ny) >= 0) return;
        px = nx;
        py = ny;
        int tile = map.t[ny][nx];
        if (tile == WorldMap.PORTAL) {
            int[] pt = map.portalAt(nx, ny);
            if (pt != null) {
                warp(pt[2], pt[3], pt[4]);
                toast(map.name);
                return;
            }
        }
        if (checkEvents()) return;
        if (tile == WorldMap.INN) {
            toast("Nơi nghỉ: nhấn OK để hồi sức và lưu game");
        } else if (tile == WorldMap.SHOP) {
            toast("Cửa hàng: nhấn OK mua thuốc (20 vàng)");
        } else if (tile == WorldMap.GRASS && U.rnd(100) < 10) {
            startBattle(Monster.spawn(map.id), -1);
        }
    }

    private boolean checkEvents() {
        for (int i = 0; i < Story.EV.length; i++) {
            int[] e = Story.EV[i];
            if (e[0] == map.id && px >= e[1] && py >= e[2] && px <= e[3] && py <= e[4] && st >= e[5] && st <= e[6]) {
                fireEvent(e);
                return true;
            }
        }
        return false;
    }

    private void fireEvent(int[] e) {
        int sid = e[7];
        if (sid == -1) {
            runScript(Story.S_GEN1 + (st - 5), MAP);
        } else if (sid == -2) {
            if (tuan.lv >= Story.LAIR_LV) {
                runScript(Story.S_GOLAIR, MAP);
            } else {
                toast("Cần đạt Lv" + Story.LAIR_LV + " mới vào được hang!");
                px = e[1] - 1;
            }
        } else if (sid == -3) {
            warp(5, 2, 6);
            toast(map.name);
        } else {
            runScript(sid, MAP);
        }
    }

    private void interact() {
        int tile = map.t[py][px];
        if (tile == WorldMap.INN) {
            healParty(100);
            if (hoaIn && hoa.hp <= 0) hoa.hp = 1;
            saveGame();
            toast("Đã nghỉ ngơi: hồi đầy HP/MP và lưu game");
        } else if (tile == WorldMap.SHOP) {
            if (gold >= 20) {
                gold -= 20;
                potions++;
                toast("Mua 1 thuốc (-20 vàng)");
            } else {
                toast("Không đủ vàng (cần 20)");
            }
        }
    }

    private void updateMenu(int pr) {
        if ((pr & (K_MENU | K_BACK)) != 0) {
            state = MAP;
            return;
        }
        if ((pr & K_LEFT) != 0) menuSel = (menuSel + 2) % 3;
        if ((pr & K_RIGHT) != 0) menuSel = (menuSel + 1) % 3;
        if ((pr & K_OK) != 0) {
            if (menuSel == 0) {
                Hero t = mostWounded();
                if (potions > 0 && t.hp < t.maxHp) {
                    potions--;
                    t.hp = Math.min(t.maxHp, t.hp + 40);
                    toast("Dùng thuốc cho " + t.name + ": +40 HP");
                } else {
                    toast("Không cần dùng thuốc");
                }
            } else if (menuSel == 1) {
                saveGame();
            } else {
                state = MAP;
            }
        }
    }

    // ================================================================ hội thoại / kịch bản

    private void runScript(int id, int ret) {
        script = Story.S[id];
        sp = 0;
        cutReturn = ret;
        cutBg = 0;
        cutName = "";
        cutText = "";
        flashT = 0;
        state = CUT;
        held = 0;
        nextLine();
    }

    private void nextLine() {
        while (script != null && sp < script.length) {
            String l = script[sp++];
            if (l.charAt(0) == '@') {
                exec(l.substring(1));
            } else {
                int bar = l.indexOf('|');
                cutName = l.substring(0, bar);
                cutText = l.substring(bar + 1);
                return;
            }
        }
        if (script != null) endScript();
    }

    private void endScript() {
        script = null;
        state = cutReturn;
        held = 0;
    }

    private void exec(String c) {
        String[] a = parts(c);
        String cmd = a[0];
        if (cmd.equals("flash")) {
            flashT = 420;
        } else if (cmd.equals("bg")) {
            cutBg = toInt(a[1]);
        } else if (cmd.equals("map")) {
            warp(toInt(a[1]), toInt(a[2]), toInt(a[3]));
        } else if (cmd.equals("st")) {
            st = toInt(a[1]);
        } else if (cmd.equals("join")) {
            hoa = Hero.hoa();
            hoa.setLevel(Math.max(2, tuan.lv));
            hoaIn = true;
        } else if (cmd.equals("leave")) {
            hoaIn = false;
        } else if (cmd.equals("helper")) {
            helpers |= 1 << toInt(a[1]);
        } else if (cmd.equals("heal")) {
            healParty(toInt(a[1]));
        } else if (cmd.equals("love")) {
            love = toInt(a[1]) == 1;
        } else if (cmd.equals("battle")) {
            script = null;
            startBattle(Monster.boss(toInt(a[1])), toInt(a[2]));
        } else if (cmd.equals("ending")) {
            script = null;
            state = END;
        }
    }

    // ================================================================ chiến đấu

    private Hero actor() {
        return bActor == 0 ? tuan : hoa;
    }

    private int atkOf(Hero hr) {
        return (hr == tuan && love) ? hr.atk * 5 / 2 : hr.atk;
    }

    private int defOf(Hero hr) {
        return (hr == tuan && love) ? hr.def * 2 : hr.def;
    }

    /** Người phụ giúp chỉ có mặt khi Tuấn còn ở thế giới có thầy cô, bạn bè (st 2-4), và không dùng được với boss. */
    private boolean helpersOK() {
        return st >= 2 && st <= 4 && foe.boss == 0;
    }

    private int[] helperList() {
        int mask = helpersOK() ? (helpers & ~bUsed) : 0;
        int n = 0;
        for (int i = 0; i < 4; i++) if ((mask & (1 << i)) != 0) n++;
        int[] r = new int[n];
        int k = 0;
        for (int i = 0; i < 4; i++) if ((mask & (1 << i)) != 0) r[k++] = i;
        return r;
    }

    private Hero mostWounded() {
        if (hoaIn && hoa.alive() && hoa.hp * 100 / hoa.maxHp < tuan.hp * 100 / tuan.maxHp) return hoa;
        return tuan;
    }

    private void startBattle(Monster m, int next) {
        foe = m;
        battleNext = next;
        bUsed = 0;
        bShield = 0;
        bActor = 0;
        bSel = 0;
        state = BATTLE;
        held = 0;
        if (m.boss > 0) say(m.name + " chặn đường! Trận chiến bắt đầu.", N_ROUND);
        else say("Một " + m.name + " (Lv" + m.lv + ") xuất hiện!", N_ROUND);
    }

    private void say(String s, int next) {
        bMsg = s;
        bNext = next;
        bPhase = B_MSG;
    }

    private void menu() {
        bPhase = B_MENU;
        bMsg = "Lượt của " + actor().name + ".";
    }

    private void beginRound() {
        bActor = 0;
        bSel = 0;
        menu();
    }

    private void updateBattle(int pr) {
        if (bPhase == B_MSG) {
            if ((pr & K_OK) != 0) advance();
            return;
        }
        if (bPhase == B_HELP) {
            int[] ids = helperList();
            if (ids.length == 0) {
                menu();
                return;
            }
            bHelpSel = clamp(bHelpSel, 0, ids.length - 1);
            if ((pr & K_UP) != 0) bHelpSel = (bHelpSel + ids.length - 1) % ids.length;
            if ((pr & K_DOWN) != 0) bHelpSel = (bHelpSel + 1) % ids.length;
            if ((pr & K_BACK) != 0) menu();
            else if ((pr & K_OK) != 0) useHelper(ids[bHelpSel]);
            return;
        }
        if ((pr & K_UP) != 0) bSel = (bSel + 4) % 5;
        if ((pr & K_DOWN) != 0) bSel = (bSel + 1) % 5;
        if ((pr & K_OK) != 0) doAction(bSel);
    }

    private void advance() {
        switch (bNext) {
            case N_SAME:
                menu();
                break;
            case N_NEXT:
                nextActor();
                break;
            case N_ROUND:
                if (love && tuan.alive()) tuan.hp = Math.min(tuan.maxHp, tuan.hp + tuan.maxHp / 10);
                beginRound();
                break;
            case N_EXIT:
                exitBattle();
                break;
            case N_LOSE:
                state = OVER;
                break;
        }
    }

    private void nextActor() {
        bActor++;
        while (bActor < partySize() && !actor().alive()) bActor++;
        if (bActor >= partySize()) {
            enemyTurn();
        } else {
            bSel = 0;
            menu();
        }
    }

    private void exitBattle() {
        int n = battleNext;
        battleNext = -1;
        foe = null;
        moveCd = 250;
        if (hoaIn && hoa.hp <= 0) hoa.hp = 1;
        state = MAP;
        if (n >= 0) runScript(n, MAP);
    }

    private void doAction(int i) {
        Hero a = actor();
        switch (i) {
            case 0: {
                int d = Math.max(1, atkOf(a) + U.rnd(5) - foe.def / 2);
                hit(d, a.name + " tấn công " + foe.name + ", gây " + d + " sát thương.");
                break;
            }
            case 1: {
                if (a == tuan) {
                    int cost = love ? 0 : 5;
                    if (a.mp < cost) {
                        say("Không đủ MP!", N_SAME);
                    } else {
                        a.mp -= cost;
                        int d = Math.max(1, atkOf(a) * 2 + U.rnd(6) - foe.def / 3);
                        hit(d, "Tuấn tung " + (love ? "Quyền Tình Yêu" : "Quyền Lực") + ", gây " + d + " sát thương!");
                    }
                } else {
                    if (a.mp < 6) {
                        say("Không đủ MP!", N_SAME);
                    } else {
                        a.mp -= 6;
                        Hero t = mostWounded();
                        int before = t.hp;
                        t.hp = Math.min(t.maxHp, t.hp + 18 + a.lv * 4);
                        say("Hoa chữa lành cho " + t.name + ", hồi " + (t.hp - before) + " HP.", N_NEXT);
                    }
                }
                break;
            }
            case 2: {
                if (potions <= 0) {
                    say("Hết thuốc rồi!", N_SAME);
                } else {
                    potions--;
                    Hero t = mostWounded();
                    int before = t.hp;
                    t.hp = Math.min(t.maxHp, t.hp + 40);
                    say(a.name + " dùng thuốc cho " + t.name + ", hồi " + (t.hp - before) + " HP.", N_NEXT);
                }
                break;
            }
            case 3: {
                if (helperList().length == 0) {
                    say(st >= 5 ? "Mọi người đang bị thương, không thể hỗ trợ!" : "Không có ai trợ giúp được lúc này.", N_SAME);
                } else {
                    bPhase = B_HELP;
                    bHelpSel = 0;
                }
                break;
            }
            case 4: {
                if (foe.boss != 0) {
                    say("Không thể bỏ chạy lúc này!", N_SAME);
                } else if (U.rnd(100) < 60) {
                    say("Cả đội chạy thoát!", N_EXIT);
                } else {
                    say("Chạy không thoát!", N_NEXT);
                }
                break;
            }
        }
    }

    private void useHelper(int id) {
        bUsed |= 1 << id;
        switch (id) {
            case 0: {
                tuan.hp = Math.min(tuan.maxHp, tuan.hp + tuan.maxHp * 35 / 100);
                if (hoaIn && hoa.alive()) hoa.hp = Math.min(hoa.maxHp, hoa.hp + hoa.maxHp * 35 / 100);
                say("GVCN niệm phép hồi sức: cả đội hồi 35% HP.", N_SAME);
                break;
            }
            case 1: {
                bShield = 3;
                say("Hiệu trưởng dựng kết giới: quái gây nửa sát thương trong 3 lượt.", N_SAME);
                break;
            }
            case 2: {
                int d = 6 + tuan.lv * 3 + U.rnd(5);
                damageFoe(d);
                if (foe.hp <= 0) win();
                else say("Bạn học lao vào đánh trợ, gây " + d + " sát thương!", N_SAME);
                break;
            }
            case 3: {
                foe.stun = 1;
                say("Cảnh sát hú còi! " + foe.name + " bị choáng, sẽ mất lượt tới.", N_SAME);
                break;
            }
        }
    }

    private void damageFoe(int d) {
        foe.hp -= d;
        // Yêu Vương Khổng Lồ: trước khi có Sức Mạnh Tình Yêu thì không thể hạ được (theo cốt truyện)
        if (foe.boss == 6 && !love) {
            int floor = foe.maxHp * 85 / 100;
            if (foe.hp < floor) foe.hp = floor;
        }
    }

    private void hit(int d, String text) {
        damageFoe(d);
        if (foe.hp <= 0) win();
        else say(text, N_NEXT);
    }

    private void win() {
        foe.hp = 0;
        int ex = foe.exp, gd = foe.gold;
        gold += gd;
        String m = (foe.boss == 5) ? "Yêu Vương loạng choạng, dường như sắp gục ngã..." : foe.name + " gục ngã!";
        if (ex > 0 || gd > 0) m += " +" + ex + " EXP, +" + gd + " vàng.";
        if (tuan.addExp(ex) > 0) m += " Tuấn lên cấp " + tuan.lv + "!";
        if (hoaIn && hoa.alive() && hoa.addExp(ex) > 0) m += " Hoa lên cấp " + hoa.lv + "!";
        if (foe.boss == 0 && U.rnd(100) < 20) {
            potions++;
            m += " Nhặt được 1 thuốc.";
        }
        if (foe.boss == 0 && st == 2 && map.id == 2) {
            trainWins++;
            if (trainWins == 4) battleNext = Story.S_TRAIN4;
            else if (trainWins == 8) battleNext = Story.S_ASSAULT;
        }
        say(m, N_EXIT);
    }

    private Hero pickTarget() {
        if (hoaIn && hoa.alive() && U.rnd(100) < 40) return hoa;
        return tuan;
    }

    private void enemyTurn() {
        if (foe.stun > 0) {
            foe.stun--;
            say(foe.name + " đang choáng, không thể hành động!", N_ROUND);
            return;
        }
        Hero t = pickTarget();
        int d = Math.max(1, foe.atk - defOf(t) + U.rnd(3));
        if (bShield > 0) {
            d = Math.max(1, d / 2);
            bShield--;
        }
        t.hp -= d;
        if (t.hp < 0) t.hp = 0;
        String m = foe.name + " tấn công " + t.name + ", gây " + d + " sát thương.";
        if (!tuan.alive()) {
            if (foe.boss == 6 && !love) {
                startLove();
                return;
            }
            say(m + " Tuấn đã gục ngã...", N_LOSE);
            return;
        }
        if (t == hoa && !hoa.alive()) m += " Hoa ngã xuống!";
        say(m, N_ROUND);
    }

    /** Tuấn gục trước Yêu Vương Khổng Lồ -> không gian tinh thần -> Sức Mạnh Tình Yêu. */
    private void startLove() {
        love = true;
        tuan.hp = tuan.maxHp;
        tuan.mp = tuan.maxMp;
        bMsg = "Sức mạnh tình yêu bùng cháy trong Tuấn!";
        bNext = N_ROUND;
        bPhase = B_MSG;
        runScript(Story.S_LOVE, BATTLE);
    }

    private void revive() {
        gold /= 2;
        love = false;
        battleNext = -1;
        foe = null;
        tuan.hp = Math.max(1, tuan.maxHp / 2);
        tuan.mp = tuan.maxMp / 2;
        if (hoaIn) {
            hoa.hp = Math.max(1, hoa.maxHp / 2);
            hoa.mp = hoa.maxMp / 2;
        }
        if (st <= 3) warp(1, 10, 10);
        else if (st == 4) warp(4, 2, 12);
        else if (st <= 10) warp(5, 2, 6);
        else warp(0, 5, 6);
        state = MAP;
        toast("Bạn tỉnh lại, mất nửa số vàng.");
    }

    // ================================================================ lưu / tải

    private boolean checkSave() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgsave", false);
            int n = rs.getNumRecords();
            rs.closeRecordStore();
            return n > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveGame() {
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bo);
            o.writeInt(1);
            o.writeInt(st);
            o.writeInt(trainWins);
            o.writeInt(helpers);
            o.writeInt(gold);
            o.writeInt(potions);
            o.writeInt(map.id);
            o.writeInt(px);
            o.writeInt(py);
            o.writeBoolean(hoaIn);
            tuan.write(o);
            if (hoaIn) hoa.write(o);
            byte[] b = bo.toByteArray();
            RecordStore rs = RecordStore.openRecordStore("rpgsave", true);
            if (rs.getNumRecords() == 0) rs.addRecord(b, 0, b.length);
            else rs.setRecord(1, b, 0, b.length);
            rs.closeRecordStore();
            hasSave = true;
            toast("Đã lưu game");
        } catch (Exception e) {
            toast("Lưu game thất bại");
        }
    }

    private void loadGame() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgsave", false);
            byte[] b = rs.getRecord(1);
            rs.closeRecordStore();
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(b));
            in.readInt();
            st = in.readInt();
            trainWins = in.readInt();
            helpers = in.readInt();
            gold = in.readInt();
            potions = in.readInt();
            int mid = in.readInt();
            int x = in.readInt();
            int y = in.readInt();
            hoaIn = in.readBoolean();
            tuan = Hero.tuan();
            tuan.read(in);
            hoa = null;
            if (hoaIn) {
                hoa = Hero.hoa();
                hoa.read(in);
            }
            love = false;
            pdir = 1;
            warp(mid, x, y);
            state = MAP;
            toast("Đã tải game");
        } catch (Exception e) {
            hasSave = false;
            toast("Không tải được dữ liệu");
        }
    }

    // ================================================================ vẽ

    private void render() {
        Graphics g = getGraphics();
        g.setFont(font);
        switch (state) {
            case TITLE: drawTitle(g); break;
            case MAP: drawMap(g); break;
            case MENU: drawMap(g); drawStatus(g); break;
            case BATTLE: drawBattle(g); break;
            case CUT: drawCut(g); break;
            case OVER: drawOver(g); break;
            case END: drawEnd(g); break;
        }
        flushGraphics();
    }

    private void drawCenter(Graphics g, String s, int y) {
        g.drawString(s, w / 2, y, Graphics.TOP | Graphics.HCENTER);
    }

    private void drawBar(Graphics g, int x, int y, int wd, int ht, int v, int max, int color) {
        g.setColor(0x333333);
        g.fillRect(x, y, wd, ht);
        if (max > 0 && v > 0) {
            g.setColor(color);
            g.fillRect(x, y, Math.max(1, wd * v / max), ht);
        }
        g.setColor(0xFFFFFF);
        g.drawRect(x, y, wd, ht);
    }

    private int drawWrapped(Graphics g, String s, int x, int y, int maxW) {
        int fh = font.getHeight();
        String line = "";
        int i = 0, n = s.length();
        while (i < n) {
            int sp2 = s.indexOf(' ', i);
            if (sp2 < 0) sp2 = n;
            String word = s.substring(i, sp2);
            String test = line.length() == 0 ? word : line + " " + word;
            if (font.stringWidth(test) > maxW && line.length() > 0) {
                g.drawString(line, x, y, TL);
                y += fh;
                line = word;
            } else {
                line = test;
            }
            i = sp2 + 1;
        }
        if (line.length() > 0) {
            g.drawString(line, x, y, TL);
            y += fh;
        }
        return y;
    }

    private void drawTitle(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x101830);
        g.fillRect(0, 0, w, h);
        g.setColor(0x223366);
        g.fillRect(0, h * 2 / 3, w, h - h * 2 / 3);
        g.setFont(big);
        g.setColor(0xFFDD33);
        drawCenter(g, "LỜI TIÊN TRI", h / 6);
        g.setFont(font);
        g.setColor(0xAAAAFF);
        drawCenter(g, "Tuấn & Hoa", h / 6 + big.getHeight() + 4);
        String[] items = {"Chơi mới", "Tiếp tục"};
        int n = hasSave ? 2 : 1;
        int y = h * 45 / 100;
        for (int i = 0; i < n; i++) {
            g.setColor(i == tSel ? 0xFFDD33 : 0xFFFFFF);
            drawCenter(g, (i == tSel ? "> " : "  ") + items[i], y + i * (fh + 6));
        }
        g.setColor(0xAAAAAA);
        drawCenter(g, "D-pad/WASD: di chuyển   OK/E: chọn", h * 2 / 3 + 6);
        drawCenter(g, "Menu/I: trạng thái   Back/Q: thoát", h * 2 / 3 + 6 + fh + 2);
    }

    private void drawMap(Graphics g) {
        int mw = map.w * TS, mh = map.h * TS;
        int camX = (mw <= w) ? -(w - mw) / 2 : clamp(px * TS + TS / 2 - w / 2, 0, mw - w);
        int camY = (mh <= h) ? -(h - mh) / 2 : clamp(py * TS + TS / 2 - h / 2, 0, mh - h);
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        int x0 = Math.max(0, camX / TS), y0 = Math.max(0, camY / TS);
        int x1 = Math.min(map.w - 1, (camX + w) / TS), y1 = Math.min(map.h - 1, (camY + h) / TS);
        for (int ty = y0; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                drawTile(g, map.t[ty][tx], tx * TS - camX, ty * TS - camY, tx, ty);
            }
        }
        for (int i = 0; i < Story.NPC.length; i++) {
            if (npcVisible(i)) {
                int[] n = Story.NPC[i];
                drawPerson(g, n[1] * TS - camX, n[2] * TS - camY, n[3], 1);
            }
        }
        drawHeroSprite(g, px * TS - camX, py * TS - camY);

        int fh = font.getHeight();
        g.setColor(0x000000);
        g.fillRect(0, 0, w, fh + 2);
        g.setColor(0xFFFFFF);
        g.drawString("Lv" + tuan.lv + " HP " + tuan.hp + "/" + tuan.maxHp + " MP " + tuan.mp + "/" + tuan.maxMp,
                2, 1, TL);
        String right = gold + "g";
        if (st == 2) right += "  Luyện " + trainWins + "/8";
        else if (st == 4) right += "  Cần Lv" + Story.LAIR_LV;
        g.drawString(right, w - 2, 1, Graphics.TOP | Graphics.RIGHT);

        if (toastTime > 0 && state != CUT) {
            int tw = Math.min(w - 4, font.stringWidth(toastMsg) + 10);
            g.setColor(0x000000);
            g.fillRect((w - tw) / 2, h - fh - 8, tw, fh + 4);
            g.setColor(0xFFFF99);
            g.drawString(toastMsg, w / 2, h - fh - 6, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void drawTile(Graphics g, int tile, int sx, int sy, int tx, int ty) {
        int baseColor = (map.base == WorldMap.FLOOR) ? map.cFloor : map.cGrass;
        switch (tile) {
            case WorldMap.FLOOR:
                g.setColor(map.cFloor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.GRASS:
                g.setColor(map.cGrass);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(map.cGrass - 0x101010);
                if (((tx * 7 + ty * 13) & 3) == 0) {
                    g.drawLine(sx + 3, sy + 10, sx + 3, sy + 7);
                    g.drawLine(sx + 11, sy + 5, sx + 11, sy + 2);
                } else if (((tx * 5 + ty * 3) & 3) == 1) {
                    g.drawLine(sx + 7, sy + 12, sx + 7, sy + 9);
                }
                break;
            case WorldMap.WALL:
                g.setColor(map.cBlock);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(map.cBlock + 0x181818);
                g.drawRect(sx, sy, TS - 1, TS - 1);
                break;
            case WorldMap.WATER:
                g.setColor(map.cBlock);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(map.cBlock + 0x203040);
                g.drawLine(sx + 2, sy + 6, sx + 7, sy + 6);
                g.drawLine(sx + 9, sy + 11, sx + 14, sy + 11);
                break;
            case WorldMap.TREE:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(0x5A3A1A);
                g.fillRect(sx + 6, sy + 10, 4, 6);
                g.setColor(map.cBlock);
                g.fillArc(sx + 1, sy, 14, 13, 0, 360);
                break;
            case WorldMap.PORTAL:
                g.setColor(0x000000);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(((tick / 300) & 1) == 0 ? 0xFFDD33 : 0xFF9900);
                g.fillRect(sx + 2, sy + 2, TS - 4, TS - 4);
                break;
            case WorldMap.INN:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(0xCC3333);
                g.fillRect(sx + 1, sy + 2, 14, 6);
                g.setColor(0xEEDDBB);
                g.fillRect(sx + 2, sy + 8, 12, 7);
                g.setColor(0x663300);
                g.fillRect(sx + 6, sy + 10, 4, 5);
                break;
            case WorldMap.SHOP:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                g.setColor(0x3366CC);
                g.fillRect(sx + 1, sy + 2, 14, 6);
                g.setColor(0xEEDDBB);
                g.fillRect(sx + 2, sy + 8, 12, 7);
                g.setColor(0xFFDD33);
                g.fillRect(sx + 6, sy + 10, 4, 4);
                break;
        }
    }

    private void drawChar(Graphics g, int sx, int sy, int body, int hair, int dir) {
        g.setColor(body);
        g.fillRect(sx + 3, sy + 7, 10, 8);
        g.setColor(0xFFCC99);
        g.fillRect(sx + 4, sy + 1, 8, 7);
        g.setColor(hair);
        g.fillRect(sx + 4, sy + 1, 8, 2);
        g.setColor(0x000000);
        if (dir == 1) {
            g.fillRect(sx + 5, sy + 5, 2, 2);
            g.fillRect(sx + 9, sy + 5, 2, 2);
        } else if (dir == 2) {
            g.fillRect(sx + 5, sy + 5, 2, 2);
        } else if (dir == 3) {
            g.fillRect(sx + 9, sy + 5, 2, 2);
        }
    }

    private void drawPerson(Graphics g, int sx, int sy, int kind, int dir) {
        if (kind == 5) { // người bị thương nằm dưới đất
            g.setColor(0x884444);
            g.fillRect(sx + 1, sy + 9, 11, 5);
            g.setColor(0xFFCC99);
            g.fillRect(sx + 11, sy + 8, 5, 5);
            return;
        }
        drawChar(g, sx, sy, BODY[kind], HAIR[kind], dir);
        if (kind == 4) { // mũ cảnh sát
            g.setColor(0x111133);
            g.fillRect(sx + 3, sy, 10, 3);
        }
    }

    private void drawHeroSprite(Graphics g, int sx, int sy) {
        drawChar(g, sx, sy, 0x2255CC, 0x442200, pdir == 0 ? 0 : (pdir == 1 ? 1 : (pdir == 2 ? 2 : 3)));
    }

    private void drawCut(Graphics g) {
        if (cutBg == 1) {
            g.setColor(0x000000);
            g.fillRect(0, 0, w, h);
        } else if (cutReturn == BATTLE && foe != null) {
            drawBattle(g);
        } else {
            drawMap(g);
        }
        int fh = font.getHeight();
        int bh = Math.max(fh * 5 + 10, h * 40 / 100);
        int by = h - bh;
        g.setColor(0x000020);
        g.fillRect(0, by, w, bh);
        g.setColor(0xCCCCFF);
        g.drawRect(2, by + 2, w - 5, bh - 5);
        int y = by + 6;
        if (cutName.length() > 0) {
            g.setColor(0xFFDD33);
            g.drawString(cutName, 8, y, TL);
            y += fh + 2;
        }
        g.setColor(0xFFFFFF);
        drawWrapped(g, cutText, 8, y, w - 18);
        if (((tick / 300) & 1) == 0) {
            g.setColor(0xFFDD33);
            g.fillTriangle(w - 18, h - 14, w - 10, h - 14, w - 14, h - 8);
        }
        if (flashT > 0 && ((flashT / 70) & 1) == 0) {
            g.setColor(0xFFFFFF);
            g.fillRect(0, 0, w, h);
        }
    }

    private void drawFighter(Graphics g, int hx, int hy, int body, int hair, boolean alive, boolean active) {
        g.setColor(alive ? 0x333366 : 0x444444);
        g.fillRect(hx - 7, hy - 6, 6, 6);
        g.fillRect(hx + 1, hy - 6, 6, 6);
        g.setColor(alive ? body : 0x666666);
        g.fillRect(hx - 8, hy - 22, 16, 16);
        g.setColor(alive ? 0xFFCC99 : 0x999999);
        g.fillRect(hx - 6, hy - 36, 12, 12);
        g.setColor(hair);
        g.fillRect(hx - 6, hy - 36, 12, 4);
        g.setColor(0x000000);
        g.fillRect(hx + 1, hy - 30, 2, 2);
        g.fillRect(hx + 4, hy - 30, 2, 2);
        if (active) {
            g.setColor(0xFFDD33);
            g.fillTriangle(hx - 4, hy - 46, hx + 4, hy - 46, hx, hy - 40);
        }
    }

    private int drawInfo(Graphics g, Hero hr, int x, int y, int bw) {
        int fh = font.getHeight();
        g.setColor(hr.alive() ? 0xFFFFFF : 0x888888);
        g.drawString(hr.name + " " + hr.hp + "/" + hr.maxHp, x, y, TL);
        y += fh;
        drawBar(g, x, y, bw, 5, hr.hp, hr.maxHp, 0x33BB33);
        y += 7;
        g.setColor(0x99BBFF);
        g.drawString("MP " + hr.mp + "/" + hr.maxMp, x, y, TL);
        return y + fh + 2;
    }

    private void drawBattle(Graphics g) {
        int fh = font.getHeight();
        int sh = h * 52 / 100;
        int ground = sh * 6 / 10;
        g.setColor(love ? 0x4A2A5A : 0x1B2A4A);
        g.fillRect(0, 0, w, sh);
        g.setColor(st >= 5 && st <= 10 ? 0x2A2030 : 0x2F5A2F);
        g.fillRect(0, ground, w, sh - ground);

        // quái
        if (foe.hp > 0) {
            int s = Math.min(foe.size, sh - 30);
            int cx = w * 55 / 100;
            int cy = Math.max(s / 2 + 24, ground - s / 2 + 8);
            g.setColor(foe.color);
            g.fillArc(cx - s / 2, cy - s / 2, s, s, 0, 360);
            g.setColor(0xFFFFFF);
            g.fillRect(cx - s / 4, cy - s / 8, 5, 5);
            g.fillRect(cx + s / 4 - 5, cy - s / 8, 5, 5);
            g.setColor(0x000000);
            g.fillRect(cx - s / 4 + 2, cy - s / 8 + 2, 2, 2);
            g.fillRect(cx + s / 4 - 3, cy - s / 8 + 2, 2, 2);
            g.drawLine(cx - s / 5, cy + s / 5, cx + s / 5, cy + s / 5);
            if (foe.stun > 0) {
                g.setColor(0xFFFF66);
                g.drawString("Choáng!", cx, cy - s / 2 - fh, Graphics.TOP | Graphics.HCENTER);
            }
        }

        // đội
        int hy = ground + 14;
        boolean pick = (bPhase != B_MSG) && state == BATTLE;
        if (hoaIn) drawFighter(g, w / 8 + 34, hy - 6, 0xFF66AA, 0x221100, hoa.alive(), pick && bActor == 1);
        drawFighter(g, w / 8 + 6, hy, 0x2255CC, 0x442200, true, pick && bActor == 0);

        // thông tin quái (trái trên)
        g.setColor(0xFFFFFF);
        g.drawString(foe.name + " Lv" + foe.lv, 6, 4, TL);
        drawBar(g, 6, 4 + fh + 1, w / 4, 6, foe.hp, foe.maxHp, 0xCC3333);

        // thông tin đội (phải trên)
        int bw = Math.max(90, w * 30 / 100);
        int x0 = w - bw - 4;
        int y = 4;
        y = drawInfo(g, tuan, x0, y, bw);
        if (hoaIn) drawInfo(g, hoa, x0, y, bw);

        // bảng điều khiển
        int py2 = sh;
        g.setColor(0x0A0A18);
        g.fillRect(0, py2, w, h - py2);
        g.setColor(0x8888CC);
        g.drawRect(2, py2 + 2, w - 5, h - py2 - 5);
        int mw = w * 58 / 100;
        g.drawLine(mw, py2 + 2, mw, h - 3);

        String msg = bMsg;
        int[] hl = null;
        if (bPhase == B_HELP) {
            hl = helperList();
            if (hl.length > 0) {
                int id = hl[clamp(bHelpSel, 0, hl.length - 1)];
                msg = HNAME[id] + ": " + HDESC[id];
            }
        }
        g.setColor(0xFFFFFF);
        drawWrapped(g, msg, 8, py2 + 6, mw - 14);
        if (bPhase == B_MSG && ((tick / 300) & 1) == 0) {
            g.setColor(0xFFDD33);
            g.fillTriangle(mw - 14, h - 14, mw - 6, h - 14, mw - 10, h - 8);
        }

        String[] items;
        int cur;
        boolean live = (bPhase != B_MSG);
        if (bPhase == B_HELP && hl != null) {
            items = new String[hl.length];
            for (int i = 0; i < hl.length; i++) items[i] = HNAME[hl[i]];
            cur = bHelpSel;
        } else {
            String skill = (bActor == 0 && tuan != null) ? (love ? "Quyền Tình Yêu" : "Quyền Lực 5MP") : "Chữa lành 6MP";
            items = new String[] {"Đánh", skill, "Thuốc x" + potions, "Trợ giúp", "Chạy"};
            cur = bSel;
        }
        int mx = mw + 6, my = py2 + 6;
        for (int i = 0; i < items.length; i++) {
            g.setColor(live ? (i == cur ? 0xFFDD33 : 0xFFFFFF) : 0x777777);
            int iy = my + i * (fh + 3);
            if (i == cur && live) g.drawString(">", mx, iy, TL);
            g.drawString(items[i], mx + 9, iy, TL);
        }
    }

    private void drawStatus(Graphics g) {
        int fh = font.getHeight();
        int m = 8;
        g.setColor(0x101828);
        g.fillRect(m, m, w - 2 * m, h - 2 * m);
        g.setColor(0xFFFFFF);
        g.drawRect(m, m, w - 2 * m, h - 2 * m);
        g.setFont(big);
        g.setColor(0xFFDD33);
        g.drawString("Trạng thái", w / 2, m + 3, Graphics.TOP | Graphics.HCENTER);
        g.setFont(font);
        int y = m + 6 + big.getHeight();
        heroLines(g, tuan, m + 8, y, fh);
        if (hoaIn) heroLines(g, hoa, w / 2 + 2, y, fh);
        y += 5 * (fh + 1) + 4;
        g.setColor(0xFFFFFF);
        g.drawString("Vàng: " + gold + "   Thuốc: " + potions, m + 8, y, TL);
        y += fh + 2;
        String hs = "";
        for (int i = 0; i < 4; i++) {
            if ((helpers & (1 << i)) != 0) hs += (hs.length() > 0 ? ", " : "") + HNAME[i];
        }
        y = drawWrapped(g, "Trợ giúp: " + (hs.length() > 0 ? hs : "chưa có"), m + 8, y, w - 2 * m - 16);
        g.setColor(0xAADDFF);
        drawWrapped(g, objective(), m + 8, y + 2, w - 2 * m - 16);

        String[] items = {"Dùng thuốc", "Lưu game", "Đóng"};
        int iy = h - m - fh - 4;
        int cw = (w - 2 * m) / 3;
        for (int i = 0; i < 3; i++) {
            g.setColor(i == menuSel ? 0xFFDD33 : 0xFFFFFF);
            g.drawString((i == menuSel ? ">" : "") + items[i], m + i * cw + cw / 2, iy, Graphics.TOP | Graphics.HCENTER);
        }
        if (toastTime > 0) {
            g.setColor(0xFFFF99);
            g.drawString(toastMsg, w / 2, iy - fh - 2, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void heroLines(Graphics g, Hero hr, int x, int y, int fh) {
        g.setColor(0xFFFFFF);
        g.drawString(hr.name + "  Lv" + hr.lv, x, y, TL);
        y += fh + 1;
        g.drawString("HP " + hr.hp + "/" + hr.maxHp, x, y, TL);
        y += fh + 1;
        g.drawString("MP " + hr.mp + "/" + hr.maxMp, x, y, TL);
        y += fh + 1;
        g.drawString("ATK " + hr.atk + "  DEF " + hr.def, x, y, TL);
        y += fh + 1;
        g.drawString("EXP " + hr.exp + "/" + hr.expNext, x, y, TL);
    }

    private void drawOver(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        g.setFont(big);
        g.setColor(0xCC3333);
        drawCenter(g, "TUẤN ĐÃ GỤC NGÃ", h / 3);
        g.setFont(font);
        g.setColor(0xFFFFFF);
        drawCenter(g, "Mất nửa số vàng.", h / 2);
        drawCenter(g, "Nhấn OK để tỉnh lại", h / 2 + fh + 4);
    }

    private void drawEnd(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x101830);
        g.fillRect(0, 0, w, h);
        g.setFont(big);
        g.setColor(0xFFDD33);
        drawCenter(g, "HẾT", h / 4);
        g.setFont(font);
        g.setColor(0xFFFFFF);
        drawCenter(g, "Cảm ơn bạn đã chơi!", h / 2 - fh);
        drawCenter(g, "Tuấn đã không còn là cậu học sinh", h / 2 + 2);
        drawCenter(g, "nhút nhát ngày nào nữa.", h / 2 + fh + 4);
        if (((tick / 400) & 1) == 0) {
            g.setColor(0xAAAAAA);
            drawCenter(g, "Nhấn OK để về màn hình chính", h - fh * 2);
        }
    }
}
