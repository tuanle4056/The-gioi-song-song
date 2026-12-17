import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import javax.microedition.rms.RecordStore;

/**
 * Canvas chính: vòng lặp, phím, màn hình (Tiêu đề, Bản đồ, Hội thoại, Chiến đấu, Trạng thái, Túi đồ, Game Over, Kết).
 * Kích thước lấy từ getWidth()/getHeight() nên chạy được cả ngang (320x240) lẫn dọc (240x320).
 *
 * Chiến đấu: quái bên TRÁI (1-3 con), đội bên PHẢI (1-4 người). Mọi con số hiện nảy trên đầu đối tượng.
 */
public class Game extends GameCanvas implements Runnable {
    private static final int TITLE = 0, MAP = 1, BATTLE = 2, MENU = 3, OVER = 4, CUT = 5, END = 6, BAG = 7;
    private static final int K_UP = 1, K_DOWN = 2, K_LEFT = 4, K_RIGHT = 8, K_OK = 16, K_MENU = 32, K_BACK = 64;
    private static final int TS = 16;
    // pha trận đánh
    private static final int B_MENU = 0, B_MSG = 1, B_HELP = 2, B_TARGET = 3, B_ANIM = 4;
    // việc làm tiếp sau một hoạt cảnh
    private static final int A_MENU = 0, A_NEXT = 1, A_ENEMY = 2, A_ROUND = 3, A_EXIT = 4, A_LOSE = 5,
            A_WIN = 6, A_START = 7, A_LOSEDO = 8;
    private static final int TL = Graphics.TOP | Graphics.LEFT;
    private static final int RIG_ROUNDS = 6; // trận ép thua: sau chừng này lượt cả đội gục
    private static final int HERO_H = 38;    // chiều cao hình nhân vật trong trận

    private static final String[] HNAME = {"GVCN", "Hiệu trưởng", "Bạn học", "Cảnh sát"};
    private static final String[] HDESC = {
        "hồi máu cho cả đội (mạnh theo cấp GVCN).",
        "kết giới, quái gây nửa sát thương vài lượt.",
        "lao vào đánh trợ, gây sát thương.",
        "hú còi, mọi quái bị choáng 1 lượt."
    };
    // NPC trên bản đồ (loại 0..6)
    private static final int[] BODY = {0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA, 0x884444, 0x333333};
    private static final int[] HAIR = {0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111, 0x442200, 0xAA2222};
    // nhân vật điều khiển (kind 0..5)
    private static final int[] HBODY = {0x2255CC, 0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA};
    private static final int[] HHAIR = {0x442200, 0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111};

    private final Main midlet;
    private Thread thread;
    private volatile boolean running;
    private volatile int held, pressed;

    private int w, h, tick;
    private int state = TITLE;
    private Font font, big, numFont;

    // trạng thái game
    private Hero[] roster = new Hero[6];
    private Hero tuan, hoa;
    private boolean hoaIn, love, lastLost, hasSave;
    private int gold, potions, st, trainWins, helpers;
    private int[] gear = new int[Hero.ITEM_NAME.length]; // số trang bị còn trong túi (theo id)
    private int px, py, pdir;
    private WorldMap[] maps = new WorldMap[6];
    private WorldMap map;
    private int moveCd, tSel, menuSel;
    private String toastMsg = "";
    private int toastTime;

    // túi đồ
    private int bagSel, bagMode, bagHero;

    // hội thoại
    private String[] script;
    private int sp, cutReturn, cutBg, flashT;
    private String cutName = "", cutText = "";
    private int[] nextTeam;

    // chiến đấu
    private Monster[] foes;
    private Hero[] bt = new Hero[1];
    private boolean bExplicit;
    private int battleNext = -1, lossMode;
    private int rType, rA, rB;                  // cách tạo lại quái khi làm lại trận
    private int bPhase, bSel, bActor, bUsed, bShield, bHelpSel, bRound, potBackup;
    private int bTimer, bAfter, bFoeIdx, bTarget, bTMode, bAct;
    private boolean bSupportUsed, bBlocked;
    private int[] heroCd = new int[6];
    private boolean[] heroStun = new boolean[6];
    private String bMsg = "", banner = "";
    private int bannerT;

    // số nảy trên đầu
    private static final int MAXF = 24;
    private int[] fX = new int[MAXF], fY = new int[MAXF], fAge = new int[MAXF], fCol = new int[MAXF];
    private String[] fS = new String[MAXF];
    private int fHead;

    public Game(Main midlet) {
        super(false);
        this.midlet = midlet;
        setFullScreenMode(true);
        w = getWidth();
        h = getHeight();
        font = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        big = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_LARGE);
        numFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_SMALL);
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

    /** Phím: D-pad, 2/4/6/8/5 (như bàn phím số), WASD + E (bàn phím QWERTY của E72). */
    private int bit(int kc) {
        switch (kc) {
            case '2': case 'w': case 'W': return K_UP;
            case '8': case 's': case 'S': return K_DOWN;
            case '4': case 'a': case 'A': return K_LEFT;
            case '6': case 'd': case 'D': return K_RIGHT;
            case '5': case 'e': case 'E': case ' ': case 10: case 13: return K_OK;
            case '*': case 'i': case 'I': case -6: return K_MENU;
            case '#': case 'q': case 'Q': case -7: return K_BACK;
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

    /** Hồi HP/MP cho mọi nhân vật; ai đang gục thì được đứng dậy. */
    private void healParty(int pct) {
        for (int i = 0; i < roster.length; i++) {
            Hero r = roster[i];
            r.hp = Math.min(r.maxHp, Math.max(1, r.hp) + r.maxHp * pct / 100);
            r.mp = Math.min(r.maxMp, r.mp + r.maxMp * pct / 100);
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

    private String fit(String s, int maxW) {
        while (s.length() > 1 && font.stringWidth(s) > maxW) s = s.substring(0, s.length() - 1);
        return s;
    }

    // ================================================================ cập nhật

    private void update(int dt) {
        tick = (tick + dt) % 1000000;
        if (toastTime > 0) toastTime -= dt;
        for (int i = 0; i < MAXF; i++) if (fS[i] != null) fAge[i] += dt;
        int pr = takePressed();
        switch (state) {
            case TITLE: updateTitle(pr); break;
            case MAP: updateMap(dt, pr); break;
            case MENU: updateMenu(pr); break;
            case BAG: updateBag(pr); break;
            case BATTLE: updateBattle(dt, pr); break;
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
        for (int i = 0; i < roster.length; i++) roster[i] = Hero.make(i);
        tuan = roster[0];
        hoa = roster[1];
        hoaIn = false;
        love = false;
        lastLost = false;
        gold = 20;
        potions = 3;
        st = 0;
        trainWins = 0;
        helpers = 0;
        for (int i = 0; i < gear.length; i++) gear[i] = 0;
        nextTeam = null;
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
            rType = 2;
            startBattle(Monster.encounter(map.id), -1, 0);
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
                state = BAG;
                bagSel = 0;
                bagMode = 0;
            } else if (menuSel == 1) {
                saveGame();
            } else {
                state = MAP;
            }
        }
    }

    // ================================================================ túi đồ

    /** Mã mục trong túi: -1 = thuốc, id > 0 = trang bị. */
    private int[] bagItems() {
        int n = potions > 0 ? 1 : 0;
        for (int i = 1; i < gear.length; i++) if (gear[i] > 0) n++;
        int[] r = new int[n];
        int k = 0;
        if (potions > 0) r[k++] = -1;
        for (int i = 1; i < gear.length; i++) if (gear[i] > 0) r[k++] = i;
        return r;
    }

    private boolean heroAvail(int i) {
        if (i == 0) return true;
        if (i == 1) return st < 4 || st >= 11;
        return st >= 1 && st <= 10;
    }

    private int[] availHeroes() {
        int n = 0;
        for (int i = 0; i < roster.length; i++) if (heroAvail(i)) n++;
        int[] r = new int[n];
        int k = 0;
        for (int i = 0; i < roster.length; i++) if (heroAvail(i)) r[k++] = i;
        return r;
    }

    private void updateBag(int pr) {
        int[] items = bagItems();
        int[] hs = availHeroes();
        if (bagMode == 0) {
            if ((pr & (K_BACK | K_MENU)) != 0) {
                state = MENU;
                return;
            }
            if (items.length == 0) return;
            bagSel = clamp(bagSel, 0, items.length - 1);
            if ((pr & K_UP) != 0) bagSel = (bagSel + items.length - 1) % items.length;
            if ((pr & K_DOWN) != 0) bagSel = (bagSel + 1) % items.length;
            if ((pr & K_OK) != 0) {
                bagMode = 1;
                bagHero = 0;
            }
        } else {
            if ((pr & (K_BACK | K_MENU)) != 0) {
                bagMode = 0;
                return;
            }
            if ((pr & (K_LEFT | K_UP)) != 0) bagHero = (bagHero + hs.length - 1) % hs.length;
            if ((pr & (K_RIGHT | K_DOWN)) != 0) bagHero = (bagHero + 1) % hs.length;
            if ((pr & K_OK) != 0) {
                int it = items[clamp(bagSel, 0, items.length - 1)];
                Hero t = roster[hs[bagHero]];
                if (it == -1) {
                    if (t.hp >= t.maxHp) {
                        toast(t.name + " đầy máu rồi");
                    } else {
                        potions--;
                        t.hp = Math.min(t.maxHp, t.hp + 40);
                        toast(t.name + " hồi 40 HP");
                    }
                } else {
                    gear[it]--;
                    int old = t.equip(it);
                    if (old > 0) gear[old]++;
                    toast(t.name + " mang " + Hero.ITEM_NAME[it]);
                }
                if (bagItems().length == 0) bagMode = 0;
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
            hoaIn = true;
        } else if (cmd.equals("leave")) {
            hoaIn = false;
        } else if (cmd.equals("helper")) {
            helpers |= 1 << toInt(a[1]);
        } else if (cmd.equals("heal")) {
            healParty(toInt(a[1]));
        } else if (cmd.equals("love")) {
            love = toInt(a[1]) == 1;
        } else if (cmd.equals("team")) {
            nextTeam = new int[a.length - 1];
            for (int i = 1; i < a.length; i++) nextTeam[i - 1] = toInt(a[i]);
        } else if (cmd.equals("gold")) {
            gold += toInt(a[1]);
        } else if (cmd.equals("potion")) {
            potions += toInt(a[1]);
        } else if (cmd.equals("item")) {
            gear[toInt(a[1])]++;
        } else if (cmd.equals("autoequip")) {
            Hero t = roster[toInt(a[1])];
            for (int i = 1; i < gear.length; i++) {
                while (gear[i] > 0) {
                    gear[i]--;
                    int old = t.equip(i);
                    if (old > 0) gear[old]++;
                    break;
                }
            }
        } else if (cmd.equals("iflost")) {
            if (lastLost) {
                script = Story.S[toInt(a[1])];
                sp = 0;
            }
        } else if (cmd.equals("battle")) {
            script = null;
            rType = 0;
            rA = toInt(a[1]);
            startBattle(Monster.group(rA), toInt(a[2]), a.length > 3 ? toInt(a[3]) : 0);
        } else if (cmd.equals("wave")) {
            script = null;
            rType = 1;
            rA = toInt(a[1]);
            rB = toInt(a[2]);
            startBattle(Monster.wave(rA, rB), toInt(a[3]), a.length > 4 ? toInt(a[4]) : 0);
        } else if (cmd.equals("ending")) {
            script = null;
            state = END;
        }
    }

    // ================================================================ chiến đấu: tiện ích

    private Hero actor() {
        return bt[bActor];
    }

    private boolean tuanIn() {
        for (int i = 0; i < bt.length; i++) if (bt[i] == tuan) return true;
        return false;
    }

    private boolean allDown() {
        for (int i = 0; i < bt.length; i++) if (bt[i].alive()) return false;
        return true;
    }

    private boolean allFoesDead() {
        for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) return false;
        return true;
    }

    private int livingFoes() {
        int n = 0;
        for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) n++;
        return n;
    }

    private int firstLivingFoe() {
        for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) return i;
        return 0;
    }

    private int heroIndex(Hero t) {
        for (int i = 0; i < bt.length; i++) if (bt[i] == t) return i;
        return 0;
    }

    private int atkOf(Hero hr) {
        int a = hr.atk + hr.bAtk;
        return (hr == tuan && love) ? a * 3 / 2 : a;
    }

    private int defOf(Hero hr) {
        int d = hr.def + hr.bDef;
        return (hr == tuan && love) ? d * 5 / 4 : d;
    }

    private int skillCost(Hero hr) {
        switch (hr.kind) {
            case 0: return love ? 4 : 5;
            case 1: return 6;
            case 2: return 8;
            case 3: return 8;
            case 4: return 4;
        }
        return 6;
    }

    /** Số lượt phải đợi sau khi dùng chiêu. */
    private int skillCdOf(Hero hr) {
        switch (hr.kind) {
            case 0: case 4: return 1;
        }
        return 2;
    }

    private String skillName(Hero hr) {
        switch (hr.kind) {
            case 0: return love ? "Quyền Tình Yêu" : "Quyền Lực";
            case 1: return "Chữa lành";
            case 2: return "Hồi sức";
            case 3: return "Kết giới";
            case 4: return "Liên hoàn";
        }
        return "Còi hú";
    }

    /** 0 không cần chọn, 1 chọn quái, 2 chọn đồng đội. */
    private int skillNeeds(Hero hr) {
        switch (hr.kind) {
            case 0: case 4: case 5: return 1;
            case 1: return 2;
        }
        return 0;
    }

    /** Trợ giúp: chỉ khi Tuấn là chính ở thế giới có thầy cô, bạn bè (st 2-4) và quái thường. */
    private boolean helpersOK() {
        return st >= 2 && st <= 4 && foes[0].boss == 0 && !bExplicit && tuanIn();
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

    private Hero[] buildTeam(int[] idx) {
        Hero[] t;
        if (idx != null) {
            t = new Hero[idx.length];
            for (int i = 0; i < idx.length; i++) t[i] = roster[idx[i]];
        } else if (hoaIn) {
            t = new Hero[] {tuan, hoa};
        } else {
            t = new Hero[] {tuan};
        }
        for (int i = 0; i < t.length; i++) if (t[i].hp <= 0) t[i].hp = 1;
        return t;
    }

    private Monster[] makeFoes() {
        if (rType == 0) return Monster.group(rA);
        if (rType == 1) return Monster.wave(rA, rB);
        return Monster.encounter(map.id);
    }

    // ---------------- vị trí trên màn hình (dùng chung cho vẽ và số nảy)

    private int panelH() {
        return 2 * (font.getHeight() + 4) + 8;
    }

    /** o[0] = tâm x, o[1] = chân (y đáy) của đối tượng thứ i trong n. */
    private void slot(boolean hero, int i, int n, int[] o) {
        int sh = h - panelH();
        int yb = sh - 12;
        int ya = yb - 92;
        if (hero) {
            int c1 = w * 64 / 100, c2 = w * 86 / 100;
            if (n == 1) { o[0] = w * 75 / 100; o[1] = yb; }
            else if (n == 2) { o[0] = i == 0 ? c1 : c2; o[1] = i == 0 ? yb : yb - 24; }
            else if (n == 3) {
                if (i == 0) { o[0] = c1; o[1] = yb; }
                else if (i == 1) { o[0] = c2; o[1] = yb; }
                else { o[0] = (c1 + c2) / 2; o[1] = ya; }
            } else { o[0] = (i % 2 == 0) ? c1 : c2; o[1] = (i < 2) ? yb : ya; }
        } else {
            if (n == 1) { o[0] = w * 25 / 100; o[1] = yb - 8; }
            else if (n == 2) { o[0] = i == 0 ? w * 16 / 100 : w * 38 / 100; o[1] = i == 0 ? yb - 26 : yb; }
            else {
                if (i == 0) { o[0] = w * 14 / 100; o[1] = ya + 20; }
                else if (i == 1) { o[0] = w * 28 / 100; o[1] = yb; }
                else { o[0] = w * 43 / 100; o[1] = ya + 20; }
            }
        }
    }

    private int foeSize(int i) {
        int sh = h - panelH();
        return foes.length == 1 ? Math.min(foes[i].size, sh - 80) : Math.min(foes[i].size, 52);
    }

    private void floatAt(int cx, int top, String s, int col) {
        int i = fHead;
        fHead = (fHead + 1) % MAXF;
        fX[i] = cx;
        fY[i] = top;
        fS[i] = s;
        fCol[i] = col;
        fAge[i] = 0;
    }

    private void floatFoe(int i, String s, int col) {
        int[] o = new int[2];
        slot(false, i, foes.length, o);
        floatAt(o[0], o[1] - foeSize(i), s, col);
    }

    private void floatHero(Hero t, String s, int col) {
        int[] o = new int[2];
        slot(true, heroIndex(t), bt.length, o);
        floatAt(o[0], o[1] - HERO_H, s, col);
    }

    private void clearFloats() {
        for (int i = 0; i < MAXF; i++) fS[i] = null;
    }

    private void anim(int ms, int after) {
        bPhase = B_ANIM;
        bTimer = ms;
        bAfter = after;
    }

    private void banner(String s, int ms) {
        banner = s;
        bannerT = ms;
    }

    private void waitOk(String s, int after) {
        bMsg = s;
        bAfter = after;
        bPhase = B_MSG;
    }

    // ================================================================ chiến đấu: luồng

    private void startBattle(Monster[] fs, int next, int mode) {
        foes = fs;
        battleNext = next;
        lossMode = mode;
        bExplicit = (nextTeam != null);
        bt = buildTeam(nextTeam);
        nextTeam = null;
        for (int i = 0; i < 6; i++) {
            heroCd[i] = 0;
            heroStun[i] = false;
        }
        potBackup = potions;
        bUsed = 0;
        bShield = 0;
        bRound = 0;
        bFoeIdx = 0;
        clearFloats();
        state = BATTLE;
        held = 0;
        String intro;
        if (fs[0].boss > 0 && fs[0].boss < 100) intro = fs.length == 1 ? fs[0].name + " chặn đường!" : "Kẻ địch chặn đường!";
        else intro = fs.length == 1 ? "Một " + fs[0].name + " xuất hiện!" : "Có " + fs.length + " quái vật xuất hiện!";
        banner(intro, 1100);
        anim(1100, A_START);
    }

    private void retryBattle() {
        foes = makeFoes();
        for (int i = 0; i < bt.length; i++) {
            bt[i].hp = bt[i].maxHp;
            bt[i].mp = bt[i].maxMp;
        }
        for (int i = 0; i < 6; i++) {
            heroCd[i] = 0;
            heroStun[i] = false;
        }
        bUsed = 0;
        bShield = 0;
        bRound = 0;
        clearFloats();
        banner("Cả đội gượng dậy, quyết thử lại!", 1100);
        anim(1100, A_START);
    }

    private void updateBattle(int dt, int pr) {
        if (bannerT > 0) bannerT -= dt;
        switch (bPhase) {
            case B_ANIM:
                bTimer -= dt;
                if ((pr & K_OK) != 0 && bTimer > 150) bTimer = 150;
                if (bTimer <= 0) proceed(bAfter);
                break;
            case B_MSG:
                if ((pr & K_OK) != 0) proceed(bAfter);
                break;
            case B_HELP:
                updateHelp(pr);
                break;
            case B_TARGET:
                updateTarget(pr);
                break;
            default:
                updateBattleMenu(pr);
                break;
        }
    }

    private void proceed(int a) {
        switch (a) {
            case A_START:
                beginRound();
                break;
            case A_MENU:
                bPhase = B_MENU;
                break;
            case A_NEXT:
                nextActor();
                break;
            case A_ENEMY:
                enemyStep();
                break;
            case A_ROUND:
                if (love && tuanIn() && tuan.alive()) healHero(tuan, tuan.maxHp * 4 / 100);
                beginRound();
                break;
            case A_WIN:
                showWin();
                break;
            case A_LOSE:
                if (lossMode == 1) {
                    banner("Cả đội gục ngã...", 1300);
                    anim(1300, A_LOSEDO);
                } else {
                    waitOk("Cả đội đã gục ngã...", A_LOSEDO);
                }
                break;
            case A_LOSEDO:
                if (lossMode == 1) leaveBattle(true);
                else if (lossMode == 2) retryBattle();
                else state = OVER;
                break;
            case A_EXIT:
                leaveBattle(false);
                break;
        }
    }

    private void beginRound() {
        bRound++;
        bActor = 0;
        while (bActor < bt.length - 1 && !bt[bActor].alive()) bActor++;
        beginTurn();
    }

    private void beginTurn() {
        Hero a = actor();
        bSupportUsed = false;
        if (heroStun[a.kind]) {
            heroStun[a.kind] = false;
            floatHero(a, "Choáng!", 0xFFFF66);
            anim(650, A_NEXT);
            return;
        }
        bBlocked = heroCd[a.kind] > 0;
        if (heroCd[a.kind] > 0) heroCd[a.kind]--;
        bSel = 0;
        bPhase = B_MENU;
    }

    private void nextActor() {
        bActor++;
        while (bActor < bt.length && !bt[bActor].alive()) bActor++;
        if (bActor >= bt.length) startEnemyPhase();
        else beginTurn();
    }

    private void leaveBattle(boolean lost) {
        int n = battleNext;
        battleNext = -1;
        foes = null;
        moveCd = 250;
        lastLost = lost;
        for (int i = 0; i < roster.length; i++) if (roster[i].hp <= 0) roster[i].hp = 1;
        state = MAP;
        if (n >= 0) runScript(n, MAP);
    }

    // ---------------- menu / chọn mục tiêu của người chơi

    private void updateBattleMenu(int pr) {
        if ((pr & K_LEFT) != 0) bSel = (bSel + 4) % 5;
        if ((pr & K_RIGHT) != 0) bSel = (bSel + 1) % 5;
        if ((pr & (K_UP | K_DOWN)) != 0) bSel = (bSel < 3) ? Math.min(bSel + 3, 4) : bSel - 3;
        if ((pr & K_OK) != 0) chooseOption(bSel);
    }

    private boolean canSkill(Hero a) {
        return !bBlocked && a.mp >= skillCost(a);
    }

    private boolean canPotion() {
        return tuanIn() && potions > 0 && !bSupportUsed;
    }

    private boolean canHelp() {
        return !bSupportUsed && helperList().length > 0;
    }

    private void chooseOption(int i) {
        Hero a = actor();
        switch (i) {
            case 0:
                startTarget(0, 1);
                break;
            case 1:
                if (bBlocked) banner("Chiêu đang hồi, hãy chờ thêm lượt!", 1000);
                else if (a.mp < skillCost(a)) banner("Không đủ MP!", 900);
                else if (skillNeeds(a) == 0) execAction(1, -1);
                else startTarget(1, skillNeeds(a));
                break;
            case 2:
                if (!tuanIn()) banner("Chỉ dùng thuốc khi có Tuấn trong trận!", 1100);
                else if (potions <= 0) banner("Hết thuốc rồi!", 900);
                else if (bSupportUsed) banner("Lượt này đã dùng trợ giúp/thuốc rồi!", 1100);
                else startTarget(2, 2);
                break;
            case 3:
                if (bSupportUsed) banner("Lượt này đã dùng trợ giúp/thuốc rồi!", 1100);
                else if (helperList().length == 0) banner(st >= 5 ? "Mọi người đang bị thương!" : "Không có ai trợ giúp được lúc này.", 1100);
                else {
                    bPhase = B_HELP;
                    bHelpSel = 0;
                }
                break;
            default:
                if (foes[0].boss != 0) banner("Không thể bỏ chạy lúc này!", 1000);
                else if (U.rnd(100) < 60) {
                    banner("Cả đội chạy thoát!", 900);
                    anim(900, A_EXIT);
                } else {
                    banner("Chạy không thoát!", 800);
                    anim(800, A_NEXT);
                }
                break;
        }
    }

    /** mode 1 = chọn quái, 2 = chọn đồng đội. */
    private void startTarget(int act, int mode) {
        bAct = act;
        bTMode = mode;
        if (mode == 1) {
            if (livingFoes() <= 1) {
                execAction(act, firstLivingFoe());
                return;
            }
            bTarget = firstLivingFoe();
        } else {
            int cnt = 0, best = 0;
            for (int i = 0; i < bt.length; i++) {
                if (!bt[i].alive()) continue;
                cnt++;
                if (bt[best].hp * 100 / bt[best].maxHp > bt[i].hp * 100 / bt[i].maxHp || !bt[best].alive()) best = i;
            }
            if (cnt <= 1) {
                execAction(act, best);
                return;
            }
            bTarget = best;
        }
        bPhase = B_TARGET;
    }

    private void updateTarget(int pr) {
        if ((pr & K_BACK) != 0) {
            bPhase = B_MENU;
            return;
        }
        int n = bTMode == 1 ? foes.length : bt.length;
        int dir = 0;
        if ((pr & (K_LEFT | K_UP)) != 0) dir = -1;
        if ((pr & (K_RIGHT | K_DOWN)) != 0) dir = 1;
        if (dir != 0) {
            for (int k = 0; k < n; k++) {
                bTarget = (bTarget + dir + n) % n;
                boolean ok = bTMode == 1 ? foes[bTarget].hp > 0 : bt[bTarget].alive();
                if (ok) break;
            }
        }
        if ((pr & K_OK) != 0) execAction(bAct, bTarget);
    }

    private void updateHelp(int pr) {
        int[] ids = helperList();
        if (ids.length == 0) {
            bPhase = B_MENU;
            return;
        }
        bHelpSel = clamp(bHelpSel, 0, ids.length - 1);
        if ((pr & (K_UP | K_LEFT)) != 0) bHelpSel = (bHelpSel + ids.length - 1) % ids.length;
        if ((pr & (K_DOWN | K_RIGHT)) != 0) bHelpSel = (bHelpSel + 1) % ids.length;
        if ((pr & K_BACK) != 0) bPhase = B_MENU;
        else if ((pr & K_OK) != 0) useHelper(ids[bHelpSel]);
    }

    // ---------------- thực hiện hành động của người chơi

    private void execAction(int act, int tgt) {
        Hero a = actor();
        if (act == 0) {
            Monster f = foes[tgt];
            int d = Math.max(1, atkOf(a) + U.rnd(5) - f.def / 2);
            hitFoe(tgt, d);
            afterHeroAction();
        } else if (act == 1) {
            doSkill(a, tgt);
        } else {
            potions--;
            bSupportUsed = true;
            healHero(bt[tgt], 40);
            anim(700, A_MENU);
        }
    }

    private void afterHeroAction() {
        if (allFoesDead()) anim(800, A_WIN);
        else anim(700, A_NEXT);
    }

    private void doSkill(Hero a, int tgt) {
        a.mp -= skillCost(a);
        heroCd[a.kind] = skillCdOf(a);
        banner(skillName(a) + "!", 800);
        switch (a.kind) {
            case 0: {
                int d = Math.max(1, atkOf(a) * 2 + U.rnd(6) - foes[tgt].def / 3);
                hitFoe(tgt, d);
                break;
            }
            case 1:
                healHero(bt[tgt], 18 + a.lv * 4);
                break;
            case 2: {
                int amt = 10 + a.lv * 3;
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) healHero(bt[i], amt);
                break;
            }
            case 3:
                bShield = Math.max(bShield, 2);
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) floatHero(bt[i], "Giáp", 0x66CCFF);
                break;
            case 4: {
                int d = Math.max(1, atkOf(a) * 3 / 2 + U.rnd(5) - foes[tgt].def / 3);
                hitFoe(tgt, d);
                break;
            }
            default:
                if (foes[tgt].rigged) {
                    floatFoe(tgt, "Vô hiệu", 0xCCCCCC);
                } else {
                    foes[tgt].stun = 1;
                    floatFoe(tgt, "Choáng!", 0xFFFF66);
                }
                break;
        }
        afterHeroAction();
    }

    /** Trợ giúp (khi Tuấn là chính): sức mạnh tính theo cấp của chính họ. Là hành động tự do. */
    private void useHelper(int id) {
        bUsed |= 1 << id;
        bSupportUsed = true;
        banner(HNAME[id] + " trợ giúp!", 800);
        switch (id) {
            case 0: {
                int amt = 8 + roster[2].lv * 5;
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) healHero(bt[i], amt);
                break;
            }
            case 1:
                bShield = 2 + roster[3].lv / 4;
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) floatHero(bt[i], "Giáp", 0x66CCFF);
                break;
            case 2: {
                int tgt = 0, low = 1 << 30;
                for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0 && foes[i].hp < low) { low = foes[i].hp; tgt = i; }
                hitFoe(tgt, 8 + roster[4].lv * 3 + U.rnd(5));
                break;
            }
            default:
                for (int i = 0; i < foes.length; i++) {
                    if (foes[i].hp > 0 && !foes[i].rigged) {
                        foes[i].stun = 1;
                        floatFoe(i, "Choáng!", 0xFFFF66);
                    }
                }
                break;
        }
        if (allFoesDead()) anim(800, A_WIN);
        else anim(750, A_MENU);
    }

    // ---------------- sát thương, hồi máu (kèm số nảy)

    private void hitFoe(int i, int d) {
        Monster f = foes[i];
        f.hp -= d;
        int floor = 0;
        if (f.boss == 6 && !love) floor = f.maxHp * 85 / 100;  // Yêu Vương Khổng Lồ: chưa có Sức Mạnh Tình Yêu thì không hạ được
        else if (f.rigged) floor = f.maxHp * 70 / 100;         // trận ép thua
        if (floor > 0 && f.hp < floor) f.hp = floor;
        if (f.hp < 0) f.hp = 0;
        floatFoe(i, "-" + d, 0xFFFFFF);
    }

    private void hitHero(Hero t, int d) {
        if (bShield > 0) d = Math.max(1, d / 2);
        t.hp = Math.max(0, t.hp - d);
        floatHero(t, "-" + d, 0xFF4040);
    }

    private void healHero(Hero t, int amt) {
        int before = t.hp;
        t.hp = Math.min(t.maxHp, t.hp + amt);
        floatHero(t, "+" + (t.hp - before), 0x44DD66);
    }

    // ---------------- lượt của quái

    private Hero pickTarget() {
        int n = 0;
        for (int i = 0; i < bt.length; i++) if (bt[i].alive()) n++;
        if (n == 0) return null;
        int k = U.rnd(n);
        for (int i = 0; i < bt.length; i++) {
            if (bt[i].alive()) {
                if (k == 0) return bt[i];
                k--;
            }
        }
        return bt[0];
    }

    private boolean teamLost() {
        return tuanIn() ? !tuan.alive() : allDown();
    }

    private void startEnemyPhase() {
        bFoeIdx = 0;
        boolean rig = false;
        for (int i = 0; i < foes.length; i++) if (foes[i].rigged && foes[i].hp > 0) rig = true;
        if (rig && bRound >= RIG_ROUNDS) {
            for (int i = 0; i < bt.length; i++) {
                if (bt[i].alive()) floatHero(bt[i], "-" + bt[i].hp, 0xFF4040);
                bt[i].hp = 0;
            }
            anim(1000, A_LOSE);
            return;
        }
        enemyStep();
    }

    private void enemyStep() {
        while (bFoeIdx < foes.length && foes[bFoeIdx].hp <= 0) bFoeIdx++;
        if (bFoeIdx >= foes.length) {
            if (bShield > 0) bShield--;
            proceed(A_ROUND);
            return;
        }
        int fi = bFoeIdx++;
        Monster f = foes[fi];
        if (f.stun > 0) {
            f.stun--;
            floatFoe(fi, "Choáng!", 0xFFFF66);
            anim(650, A_ENEMY);
            return;
        }
        boolean useSk = false;
        if (f.cdLeft > 0) f.cdLeft--;
        else if (f.skill != Monster.SK_NONE && U.rnd(100) < 65) useSk = true;

        if (useSk) {
            f.cdLeft = f.skillCd;
            banner(f.skillName + "!", 900);
            if (f.skill == Monster.SK_HEAL) {
                int before = f.hp;
                f.hp = Math.min(f.maxHp, f.hp + f.maxHp / 5);
                floatFoe(fi, "+" + (f.hp - before), 0x44DD66);
            } else if (f.skill == Monster.SK_SWEEP) {
                for (int i = 0; i < bt.length; i++) {
                    if (bt[i].alive()) hitHero(bt[i], Math.max(1, f.atk * 9 / 10 - defOf(bt[i]) + U.rnd(3)));
                }
            } else {
                Hero t = pickTarget();
                if (t != null) {
                    int mul = (f.skill == Monster.SK_HEAVY) ? 2 : 1;
                    hitHero(t, Math.max(1, f.atk * mul - defOf(t) + U.rnd(3)));
                    if (f.skill == Monster.SK_STUN && t.alive()) {
                        heroStun[t.kind] = true;
                        floatHero(t, "Choáng!", 0xFFFF66);
                    }
                }
            }
        } else {
            int fatk = f.atk;
            if (f.boss == 6 && !love) fatk = fatk * 3 / 2; // trước khi có Sức Mạnh Tình Yêu: Tuấn bị đánh bay rất nhanh
            for (int k = 0; k < Math.max(1, f.hits); k++) {
                Hero t = pickTarget();
                if (t == null) break;
                hitHero(t, Math.max(1, fatk - defOf(t) + U.rnd(3)));
            }
        }
        if (teamLost()) {
            if (tuanIn() && foes[0].boss == 6 && !love) {
                startLove();
                return;
            }
            anim(900, A_LOSE);
            return;
        }
        anim(750, A_ENEMY);
    }

    // ---------------- kết thúc trận

    private void showWin() {
        int ex = 0, gd = 0;
        for (int i = 0; i < foes.length; i++) {
            ex += foes[i].exp;
            gd += foes[i].gold;
        }
        gold += gd;
        // người nhận EXP: trận điều khiển nhiều người thì chia đều; trận thường (Tuấn là chính) chỉ Tuấn nhận, cấp người khác giữ nguyên
        int cnt = 0;
        for (int i = 0; i < bt.length; i++) if (bExplicit || bt[i] == tuan) cnt++;
        int share = cnt > 0 ? ex / cnt : 0;
        if (ex > 0 && share < 1) share = 1;
        String m = "THẮNG!";
        if (share > 0) m += "\nMỗi người +" + share + " EXP";
        if (gd > 0) m += "\n+" + gd + " vàng";
        for (int i = 0; i < bt.length; i++) {
            Hero r = bt[i];
            if (!(bExplicit || r == tuan)) continue;
            if (r.addExp(share) > 0) m += "\n" + r.name + " lên cấp " + r.lv + "!";
        }
        int drop = 0;
        if (foes[0].boss == 0) {
            for (int i = 0; i < foes.length; i++) if (U.rnd(100) < 15) drop++;
        }
        if (drop > 0) {
            potions += drop;
            m += "\nNhặt được " + drop + " thuốc";
        }
        if (foes[0].boss == 0 && st == 2 && map.id == 2) {
            trainWins++;
            if (trainWins == 4) battleNext = Story.S_TRAIN4;
            else if (trainWins == 8) battleNext = Story.S_ASSAULT;
        }
        waitOk(m, A_EXIT);
    }

    /** Tuấn gục trước Yêu Vương Khổng Lồ -> không gian tinh thần -> Sức Mạnh Tình Yêu. */
    private void startLove() {
        love = true;
        tuan.hp = tuan.maxHp;
        tuan.mp = tuan.maxMp;
        String refund = "";
        if (potions < potBackup) {
            potions = potBackup;
            refund = " (Thuốc đã dùng được hoàn lại.)";
        }
        for (int i = 0; i < 6; i++) heroCd[i] = 0;
        banner("Sức mạnh tình yêu bùng cháy trong Tuấn!" + refund, 1800);
        anim(1200, A_ROUND);
        runScript(Story.S_LOVE, BATTLE);
    }

    private void revive() {
        gold /= 2;
        love = false;
        battleNext = -1;
        foes = null;
        nextTeam = null;
        for (int i = 0; i < roster.length; i++) {
            Hero r = roster[i];
            r.hp = Math.max(1, r.maxHp / 2);
            r.mp = r.maxMp / 2;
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
            o.writeInt(3);
            o.writeInt(st);
            o.writeInt(trainWins);
            o.writeInt(helpers);
            o.writeInt(gold);
            o.writeInt(potions);
            for (int i = 0; i < gear.length; i++) o.writeInt(gear[i]);
            o.writeInt(map.id);
            o.writeInt(px);
            o.writeInt(py);
            o.writeBoolean(hoaIn);
            for (int i = 0; i < roster.length; i++) roster[i].write(o);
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
            if (in.readInt() != 3) {
                hasSave = false;
                toast("Dữ liệu cũ, hãy chơi mới");
                return;
            }
            st = in.readInt();
            trainWins = in.readInt();
            helpers = in.readInt();
            gold = in.readInt();
            potions = in.readInt();
            for (int i = 0; i < gear.length; i++) gear[i] = in.readInt();
            int mid = in.readInt();
            int x = in.readInt();
            int y = in.readInt();
            hoaIn = in.readBoolean();
            for (int i = 0; i < roster.length; i++) {
                roster[i] = Hero.make(i);
                roster[i].read(in);
            }
            tuan = roster[0];
            hoa = roster[1];
            love = false;
            lastLost = false;
            nextTeam = null;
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
            case BAG: drawBag(g); break;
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
        drawCenter(g, "D-pad/2468/WASD: di chuyển   OK/5/E: chọn", h * 2 / 3 + 6);
        drawCenter(g, "Menu/*/I: trạng thái   Back/#/Q: thoát", h * 2 / 3 + 6 + fh + 2);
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
        drawChar(g, px * TS - camX, py * TS - camY, HBODY[0], HHAIR[0], pdir);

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

    private void drawCut(Graphics g) {
        if (cutBg == 1) {
            g.setColor(0x000000);
            g.fillRect(0, 0, w, h);
        } else if (cutReturn == BATTLE && foes != null) {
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

    // ---------------- vẽ trận đánh

    private void drawArrow(Graphics g, int cx, int y, int col) {
        g.setColor(col);
        g.fillTriangle(cx - 5, y, cx + 5, y, cx, y + 7);
    }

    private void drawFoe(Graphics g, int i) {
        Monster f = foes[i];
        if (f.hp <= 0) return;
        int fh = font.getHeight();
        int[] o = new int[2];
        slot(false, i, foes.length, o);
        int s = foeSize(i);
        int cx = o[0], base = o[1], top = base - s;
        // thân
        g.setColor(f.color);
        g.fillArc(cx - s / 2, top, s, s, 0, 360);
        g.setColor(0xFFFFFF);
        g.fillRect(cx - s / 4, top + s * 2 / 5, 5, 5);
        g.fillRect(cx + s / 4 - 5, top + s * 2 / 5, 5, 5);
        g.setColor(0x000000);
        g.fillRect(cx - s / 4 + 2, top + s * 2 / 5 + 2, 2, 2);
        g.fillRect(cx + s / 4 - 3, top + s * 2 / 5 + 2, 2, 2);
        g.drawLine(cx - s / 5, top + s * 3 / 4, cx + s / 5, top + s * 3 / 4);
        // thanh máu + tên + cấp ngay trên đầu
        int maxW = foes.length == 1 ? w * 46 / 100 : (foes.length == 2 ? w * 21 / 100 : w * 28 / 100);
        int bw = Math.max(40, Math.min(maxW, s + 14));
        drawBar(g, cx - bw / 2, top - 8, bw, 5, f.hp, f.maxHp, 0xCC3333);
        String t = fit(f.name + " Lv" + f.lv, Math.max(maxW, bw));
        g.setColor(0xFFFFFF);
        g.drawString(t, cx - font.stringWidth(t) / 2, top - 10 - fh, TL);
        if (f.stun > 0) {
            g.setColor(0xFFFF66);
            g.drawString("*", cx + bw / 2 + 2, top - 10 - fh, TL);
        }
        if (bPhase == B_TARGET && bTMode == 1 && bTarget == i) drawArrow(g, cx, top - 20 - fh, 0xFF5050);
    }

    private void drawFighter(Graphics g, int hx, int hy, int body, int hair, boolean alive) {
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
        g.fillRect(hx - 4, hy - 30, 2, 2);
        g.fillRect(hx - 1, hy - 30, 2, 2);
    }

    private void drawHeroB(Graphics g, int i) {
        Hero hr = bt[i];
        int fh = font.getHeight();
        int[] o = new int[2];
        slot(true, i, bt.length, o);
        int cx = o[0], base = o[1];
        drawFighter(g, cx, base, HBODY[hr.kind], HHAIR[hr.kind], hr.alive());
        int bw = 60;
        int barH = fh - 2;
        int infoTop = base - HERO_H - (fh + barH + 7) - 4;
        // tên + cấp
        g.setColor(hr.alive() ? 0xFFFFFF : 0x888888);
        String t = fit(hr.name + " Lv" + hr.lv, w * 22 / 100);
        g.drawString(t, cx - font.stringWidth(t) / 2, infoTop, TL);
        // thanh máu, số máu/tổng ghi ngay trên thanh
        int by = infoTop + fh + 1;
        drawBar(g, cx - bw / 2, by, bw, barH, hr.hp, hr.maxHp, 0x33BB33);
        String hp = hr.hp + "/" + hr.maxHp;
        int tx = cx - font.stringWidth(hp) / 2;
        g.setColor(0x000000);
        g.drawString(hp, tx + 1, by + 1, TL);
        g.setColor(0xFFFFFF);
        g.drawString(hp, tx, by, TL);
        // thanh MP mảnh bên dưới
        drawBar(g, cx - bw / 2, by + barH + 2, bw, 3, hr.mp, hr.maxMp, 0x3377DD);
        boolean turn = (bPhase == B_MENU || bPhase == B_HELP || bPhase == B_TARGET) && bActor == i;
        if (turn) drawArrow(g, cx, infoTop - 10, 0xFFDD33);
        if (bPhase == B_TARGET && bTMode == 2 && bTarget == i) drawArrow(g, cx, infoTop - 10, 0x44DD66);
    }

    private void drawBattle(Graphics g) {
        int fh = font.getHeight();
        int ph = panelH();
        int sh = h - ph;
        int ground = sh * 55 / 100;
        g.setColor(love ? 0x4A2A5A : 0x1B2A4A);
        g.fillRect(0, 0, w, sh);
        g.setColor(st >= 5 && st <= 10 ? 0x2A2030 : 0x2F5A2F);
        g.fillRect(0, ground, w, sh - ground);

        // vẽ từ trên xuống dưới theo chân
        int nf = foes.length, nh = bt.length, tot = nf + nh;
        int[] ord = new int[tot];
        int[] key = new int[tot];
        int[] o = new int[2];
        for (int i = 0; i < nf; i++) {
            slot(false, i, nf, o);
            ord[i] = i;
            key[i] = o[1];
        }
        for (int i = 0; i < nh; i++) {
            slot(true, i, nh, o);
            ord[nf + i] = 10 + i;
            key[nf + i] = o[1];
        }
        for (int a = 1; a < tot; a++) {
            int kv = key[a], ov = ord[a], b = a - 1;
            while (b >= 0 && key[b] > kv) {
                key[b + 1] = key[b];
                ord[b + 1] = ord[b];
                b--;
            }
            key[b + 1] = kv;
            ord[b + 1] = ov;
        }
        for (int a = 0; a < tot; a++) {
            if (ord[a] >= 10) drawHeroB(g, ord[a] - 10);
            else drawFoe(g, ord[a]);
        }

        // số nảy trên đầu
        g.setFont(numFont);
        for (int i = 0; i < MAXF; i++) {
            if (fS[i] == null) continue;
            if (fAge[i] > 950) {
                fS[i] = null;
                continue;
            }
            int rise = fAge[i] < 250 ? fAge[i] * 22 / 250 : 22 + (fAge[i] - 250) * 14 / 700;
            int x = fX[i] - numFont.stringWidth(fS[i]) / 2;
            int y = fY[i] - rise - numFont.getHeight();
            g.setColor(0x000000);
            g.drawString(fS[i], x + 1, y + 1, TL);
            g.drawString(fS[i], x - 1, y + 1, TL);
            g.setColor(fCol[i]);
            g.drawString(fS[i], x, y, TL);
        }
        g.setFont(font);

        // thông báo ngắn (tên chiêu, cảnh báo)
        if (bannerT > 0 && banner.length() > 0) {
            int tw = Math.min(w - 8, font.stringWidth(banner) + 12);
            g.setColor(0x000000);
            g.fillRect((w - tw) / 2, 4, tw, fh + 4);
            g.setColor(0xFFDD33);
            g.drawRect((w - tw) / 2, 4, tw, fh + 4);
            g.drawString(fit(banner, w - 20), w / 2, 6, Graphics.TOP | Graphics.HCENTER);
        }

        drawBattlePanel(g, sh, fh);

        // bảng kết quả
        if (bPhase == B_MSG) {
            int lines = 1;
            for (int i = 0; i < bMsg.length(); i++) if (bMsg.charAt(i) == '\n') lines++;
            int bw2 = Math.min(w - 20, 200), bh2 = lines * (fh + 2) + 14;
            int bx = (w - bw2) / 2, by = Math.max(4, (sh - bh2) / 2);
            g.setColor(0x000020);
            g.fillRect(bx, by, bw2, bh2);
            g.setColor(0xCCCCFF);
            g.drawRect(bx, by, bw2, bh2);
            int y = by + 7, from = 0;
            for (int i = 0; i <= bMsg.length(); i++) {
                if (i == bMsg.length() || bMsg.charAt(i) == '\n') {
                    String ln = bMsg.substring(from, i);
                    g.setColor(from == 0 ? 0xFFDD33 : 0xFFFFFF);
                    g.drawString(ln, w / 2, y, Graphics.TOP | Graphics.HCENTER);
                    y += fh + 2;
                    from = i + 1;
                }
            }
            if (((tick / 300) & 1) == 0) {
                g.setColor(0xFFDD33);
                g.fillTriangle(bx + bw2 - 16, by + bh2 - 10, bx + bw2 - 8, by + bh2 - 10, bx + bw2 - 12, by + bh2 - 4);
            }
        }
    }

    private void drawBattlePanel(Graphics g, int sh, int fh) {
        int ph = h - sh;
        g.setColor(0x0A0A18);
        g.fillRect(0, sh, w, ph);
        g.setColor(0x8888CC);
        g.drawLine(0, sh, w, sh);
        int cw = (w - 12) / 3;
        int r1 = sh + 5, r2 = sh + 5 + fh + 4;
        if (bPhase == B_HELP) {
            int[] hl = helperList();
            for (int i = 0; i < hl.length; i++) {
                g.setColor(i == bHelpSel ? 0xFFDD33 : 0xFFFFFF);
                g.drawString((i == bHelpSel ? ">" : " ") + HNAME[hl[i]], 8 + (i % 3) * cw, i < 3 ? r1 : r2, TL);
            }
            if (hl.length > 0) {
                int id = hl[clamp(bHelpSel, 0, hl.length - 1)];
                g.setColor(0xAADDFF);
                g.drawString(fit(HNAME[id] + ": " + HDESC[id], w - 16), 8, r2 + (hl.length > 3 ? fh : 0), TL);
            }
            return;
        }
        if (bPhase == B_TARGET) {
            g.setColor(0xFFFFFF);
            g.drawString(bTMode == 1 ? "Chọn quái: bấm trái/phải, OK để đánh" : "Chọn người: bấm trái/phải, OK để dùng", 8, r1, TL);
            g.setColor(0xAAAAAA);
            g.drawString("Back: hủy", 8, r2, TL);
            return;
        }
        Hero a = bt[clamp(bActor, 0, bt.length - 1)];
        boolean live = (bPhase == B_MENU);
        String sk = skillName(a) + " " + skillCost(a) + "MP";
        if (bBlocked) sk = skillName(a) + " (chờ)";
        String[] items = {"Đánh", sk, "Thuốc x" + potions, "Trợ giúp", "Chạy"};
        boolean[] ok = {true, canSkill(a), canPotion(), canHelp(), foes[0].boss == 0};
        for (int i = 0; i < 5; i++) {
            int x = 8 + (i % 3) * cw;
            int y = i < 3 ? r1 : r2;
            int col = !live ? 0x666666 : (!ok[i] ? 0x777777 : (i == bSel ? 0xFFDD33 : 0xFFFFFF));
            g.setColor(col);
            if (live && i == bSel) g.drawString(">", x - 6, y, TL);
            g.drawString(fit(items[i], cw - 6), x + 2, y, TL);
        }
        g.setColor(0x99BBFF);
        g.drawString("MP " + a.mp + "/" + a.maxMp, 8 + 2 * cw + 2, r2, TL);
    }

    // ---------------- trạng thái và túi đồ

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

        String[] items = {"Túi đồ", "Lưu game", "Đóng"};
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
        g.drawString("ATK " + (hr.atk + hr.bAtk) + "  DEF " + (hr.def + hr.bDef), x, y, TL);
        y += fh + 1;
        g.drawString("EXP " + hr.exp + "/" + hr.expNext, x, y, TL);
    }

    private void drawBag(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x101828);
        g.fillRect(0, 0, w, h);
        g.setFont(big);
        g.setColor(0xFFDD33);
        g.drawString("Túi đồ", w / 2, 4, Graphics.TOP | Graphics.HCENTER);
        g.setFont(font);
        int top = 8 + big.getHeight();
        int[] items = bagItems();
        int[] hs = availHeroes();
        int lw = w * 46 / 100;
        g.setColor(0x8888CC);
        g.drawRect(4, top, lw, h - top - fh - 12);
        if (items.length == 0) {
            g.setColor(0xAAAAAA);
            g.drawString("Túi trống", 10, top + 6, TL);
        }
        bagSel = clamp(bagSel, 0, Math.max(0, items.length - 1));
        for (int i = 0; i < items.length; i++) {
            int y = top + 6 + i * (fh + 3);
            if (y > h - fh * 3) break;
            int it = items[i];
            String s;
            if (it == -1) s = "Thuốc x" + potions + " (+40 HP)";
            else s = Hero.ITEM_NAME[it] + " x" + gear[it] + (Hero.ITEM_TYPE[it] == 1 ? " (ATK +" : " (DEF +") + Hero.ITEM_BONUS[it] + ")";
            g.setColor(i == bagSel ? (bagMode == 0 ? 0xFFDD33 : 0xFFAA33) : 0xFFFFFF);
            g.drawString((i == bagSel ? ">" : " ") + fit(s, lw - 10), 8, y, TL);
        }
        // phần chọn nhân vật
        int rx = 4 + lw + 8;
        g.setColor(0xFFFFFF);
        g.drawString(bagMode == 1 ? "Dùng cho ai?" : "Nhân vật", rx, top, TL);
        int y = top + fh + 4;
        for (int i = 0; i < hs.length; i++) {
            Hero hr = roster[hs[i]];
            boolean sel = bagMode == 1 && i == bagHero;
            g.setColor(sel ? 0xFFDD33 : 0xCCCCCC);
            g.drawString((sel ? ">" : " ") + fit(hr.name + " Lv" + hr.lv + " " + hr.hp + "/" + hr.maxHp, w - rx - 6), rx, y, TL);
            y += fh + 1;
            String eq = (hr.wId > 0 ? Hero.ITEM_NAME[hr.wId] : "-") + " / " + (hr.aId > 0 ? Hero.ITEM_NAME[hr.aId] : "-");
            g.setColor(0x888899);
            g.drawString(fit("   " + eq + "  ATK " + (hr.atk + hr.bAtk) + " DEF " + (hr.def + hr.bDef), w - rx - 6), rx, y, TL);
            y += fh + 3;
            if (y > h - fh * 3) break;
        }
        g.setColor(0xAAAAAA);
        g.drawString(bagMode == 0 ? "OK: chọn đồ   Back: đóng" : "OK: dùng/mang   Back: hủy", 6, h - fh - 4, TL);
        if (toastTime > 0) {
            g.setColor(0xFFFF99);
            g.drawString(fit(toastMsg, w - 12), w / 2, h - fh * 2 - 6, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void drawOver(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        g.setFont(big);
        g.setColor(0xCC3333);
        drawCenter(g, "ĐỘI ĐÃ GỤC NGÃ", h / 3);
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
