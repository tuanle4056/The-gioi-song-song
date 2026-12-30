import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.GameCanvas;
import javax.microedition.rms.RecordStore;

/**
 * Canvas chính: vòng lặp, phím, màn hình, bản đồ, quái chạy trên bản đồ, menu, nhiệm vụ, cửa hàng, túi đồ, chiến đấu.
 * Kích thước lấy từ getWidth()/getHeight() nên chạy được cả ngang (320x240) lẫn dọc (240x320).
 */
public class Game extends GameCanvas implements Runnable {
    private static final int TITLE = 0, MAP = 1, BATTLE = 2, LIST = 3, OVER = 4, CUT = 5, END = 6, MINI = 7;
    private static final int L_PICK = 12, L_GAMES = 13, L_HELP = 14;
    private int pick, arLv = 5;
    private int[] heroFloor = new int[6];
    private MiniGame mini;
    private int jobI, jobS, jobP;
    private int jobsDone; // số việc làng đã xong, xen vào chuỗi nhiệm vụ
    private boolean jobMini;
    private int jolt;
    private int skSeen = -1, skSince, endStep, endAt;
    private Image boss;
    private static final int K_UP = 1, K_DOWN = 2, K_LEFT = 4, K_RIGHT = 8, K_OK = 16, K_MENU = 32, K_BACK = 64;
    private static final int TS = 16;
    // loại danh sách
    private static final int L_TITLE = 0, L_MAIN = 1, L_STATUS = 2, L_BAG = 3, L_BAGHERO = 4, L_SHOP = 5, L_SMITH = 6,
            L_TRAVEL = 7, L_SET = 8, L_NPC = 9, L_JOURNAL = 10, L_CHEAT = 11;
    private static final int[] CODE = {K_UP, K_UP, K_DOWN, K_DOWN, K_LEFT, K_RIGHT, K_LEFT, K_RIGHT, K_OK};
    private int codeAt;
    // pha trận đánh
    private static final int B_MENU = 0, B_MSG = 1, B_SKILL = 2, B_TARGET = 3, B_ANIM = 4;
    // việc làm tiếp sau một hoạt cảnh
    private static final int A_MENU = 0, A_NEXT = 1, A_ENEMY = 2, A_ROUND = 3, A_EXIT = 4, A_LOSE = 5,
            A_WIN = 6, A_START = 7, A_LOSEDO = 8;
    private static final int TL = Graphics.TOP | Graphics.LEFT;
    private static final int RIG_ROUNDS = 6; // trận ép thua: sau chừng này lượt cả đội gục
    private static final int HERO_H = 38;    // chiều cao hình nhân vật trong trận
    private static final int ME = 6;         // số quái tối đa chạy trên một bản đồ
    private static final int TRAVEL_COST = 30;

    // NPC trên bản đồ (loại 0..10)
    private static final int[] BODY = {0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA, 0x884444, 0x333333, 0xAA7722, 0x777777, 0xFFFFFF, 0x66AA66};
    private static final int[] HAIR = {0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111, 0x442200, 0xAA2222, 0xDDDDDD, 0x222222, 0x442200, 0x553311};
    private static final int[] NPCP = {1, 2, 3, 4, 5, 0, 6, 7, 8, 9, 10}; // loại NPC -> mã hình
    // nhân vật điều khiển (kind 0..5)
    private static final int[] HBODY = {0x2255CC, 0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA};
    private static final int[] HHAIR = {0x442200, 0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111};
    private static final int[] GCOL = {0xCCCC33, 0x4466FF, 0xEEEEEE, 0xEE8844, 0x3399FF, 0x22AA44, 0xCC9944, 0x888888,
            0xAA55CC, 0x44CC88, 0x6699CC, 0xDDAA44, 0x55AAEE, 0xCCEEFF, 0xCC2244};
    // chữ số nhỏ 3x5 (0-9 và dấu /)
    private static final String[] DIG = {"111101101101111", "010110010010111", "111001111100111", "111001111001111",
            "101101111001001", "111100111001111", "111100111101111", "111001001001001", "111101111101111", "111101111001111",
            "001001010100100"};

    private final Main midlet;
    private Thread thread;
    private volatile boolean running;
    private volatile int held, pressed;

    private int w, h, tick;
    private int state = TITLE;
    private Font font, big, numFont;

    // ---- trạng thái game ----
    private Hero[] roster = new Hero[6];
    private Hero tuan;
    private boolean love, lastLost, hasSave, leaveLair;
    private int gold, potions, mpots, st, towerFloor, arenaWins;
    private int[] gear = new int[Items.N];
    private int[] frag = new int[Items.N];
    private int[] qs = new int[Quests.N], qp = new int[Quests.N];
    private int coopPartner = -1, coopLeft, coopQuest = -1;
    private boolean coopX2;
    private int speed = 1;
    private boolean autosave = true;
    private int px, py, pdir;
    private WorldMap[] maps = new WorldMap[WorldMap.N];
    private WorldMap map;
    private int moveCd, walkT, stepN, mdx, mdy;
    private static final int WALK = 150;
    private String toastMsg = "";
    private int toastTime;

    // ---- quái chạy trên bản đồ ----
    private int[] ex = new int[ME], ey = new int[ME], en = new int[ME], ecd = new int[ME], eidx = new int[ME];
    private boolean[] eon = new boolean[ME];
    private int contactCd, battleEntity = -1, bKind;

    // ---- danh sách / menu ----
    private int lType, lArg, lSel, lTop, lN;
    private int[] stT = new int[8], stA = new int[8];
    private int stN;
    private String[] lItems = new String[80];
    private boolean[] lOn = new boolean[80];
    private int[] lId = new int[80];
    private String lTitle = "";
    private boolean lFromTitle;

    // ---- hội thoại ----
    private String[] script;
    private int sp, cutReturn, cutBg, flashT;
    private int cutImg, imgT;
    private int[] fadePix; // ảnh menu đang mờ dần
    private int fadeT;
    private static final int FADE = 2000;
    private String cutName = "", cutText = "";
    private int[] nextTeam;

    // ---- chiến đấu ----
    private Monster[] foes;
    private Hero[] bt = new Hero[1];
    private boolean bExplicit;
    private int battleNext = -1, lossMode;
    private int rType, rA, rB;
    private int bPhase, bSel, bActor, bShield, bRound, potBackup;
    private int bTimer, bAfter, bFoeIdx, bTarget, bTMode, bAct, bSkSel, bSkill;
    private boolean bSupportUsed, bPotAsk, bMp;
    private int mpBackup;
    private int[][] heroCd = new int[6][4];
    private boolean[] heroStun = new boolean[6];
    private String bMsg = "", banner = "";
    private int bannerT;

    // ---- số nảy trên đầu ----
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
        loadSettings();
        hasSave = checkSave();
        openRoot(L_TITLE, 0);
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
        Sound.stop();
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
        toastTime = 2600;
    }

    private void warp(int id, int x, int y) {
        map = getMap(id);
        px = x;
        py = y;
        moveCd = 200;
        walkT = 0;
        contactCd = 1500;
        spawnEntities();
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

    private String fit(String s, int maxW) {
        while (s.length() > 1 && font.stringWidth(s) > maxW) s = s.substring(0, s.length() - 1);
        return s;
    }

    /** Người chơi đã có thể dùng Map/Cửa hàng (sau khi về làng). */
    private boolean hubOpen() {
        return st >= 2 && st != 3 && st < 11;
    }

    /** Sát thương: ATK giảm dần khi DEF cao, tránh DEF cao làm đòn đánh về 0. */
    private int dmgCalc(int atk, int def) {
        return Math.max(1, atk * 100 / (100 + def) + U.rnd(Math.max(2, atk / 12)));
    }

    // ================================================================ cập nhật

    private void update(int dt) {
        tick = (tick + dt) % 1000000;
        Fx.update(dt);
        Sound.music(state == BATTLE ? (foes[0].boss > 0 ? 2 : 1) : (state == END ? 2 : 0));
        if (toastTime > 0) toastTime -= dt;
        for (int i = 0; i < MAXF; i++) if (fS[i] != null) fAge[i] += dt;
        int pr = takePressed();
        if (fadePix != null) { // đang chuyển cảnh: khoá phím, game đứng chờ
            fadeT += dt;
            if (fadeT < FADE) return;
            fadePix = null;
            held = 0;
            return;
        }
        if (cutImg > 0) imgT += dt;
        switch (state) {
            case TITLE: case LIST: updateList(pr); break;
            case MAP: updateMap(dt, pr); break;
            case BATTLE: updateBattle(dt, pr); break;
            case MINI:
                mini.update(pr, dt);
                if (mini.over) endMini();
                break;
            case CUT:
                if (flashT > 0) flashT -= dt;
                if ((pr & K_OK) != 0) nextLine();
                break;
            case OVER:
                if ((pr & K_OK) != 0) revive();
                break;
            case END:
                if (endStep == 1) {
                    int el = (tick - endAt + 1000000) % 1000000;
                    if (el > 8000 || (el > 4000 && (pr & K_OK) != 0)) {
                        boss = null;
                        hasSave = checkSave();
                        openRoot(L_TITLE, 0);
                    }
                } else if ((pr & K_OK) != 0) {
                    endStep = 1;
                    endAt = tick;
                } else if (endStep == 2) {
                    hasSave = checkSave();
                    openRoot(L_TITLE, 0);
                }
                break;
        }
    }

    private void newGame() {
        for (int i = 0; i < roster.length; i++) roster[i] = Hero.make(i);
        tuan = roster[0];
        love = false;
        lastLost = false;
        gold = 20;
        potions = 3;
        mpots = 1;
        st = 0;
        towerFloor = 0;
        heroFloor = new int[6];
        jobI = jobS = jobP = 0;
        jobsDone = 0;
        arenaWins = 0;
        coopPartner = -1;
        coopLeft = 0;
        coopQuest = -1;
        coopX2 = false;
        for (int i = 0; i < Items.N; i++) {
            gear[i] = 0;
            frag[i] = 0;
        }
        for (int i = 0; i < Quests.N; i++) {
            qs[i] = 0;
            qp[i] = 0;
        }
        nextTeam = null;
        pdir = 3;
        lFromTitle = false;
        warp(0, 7, 6);
        state = MAP;
        runScript(Story.S_PROLOGUE, MAP);
    }

    // ================================================================ bản đồ

    private void updateMap(int dt, int pr) {
        if (reward != null) {
            rewardT += dt;
            if ((pr != 0 && rewardT > 900) || rewardT > 7000) reward = null;
            return;
        }
        if (contactCd > 0) contactCd -= dt;
        if (walkT > 0) walkT -= dt;
        if (pr != 0) {
            if ((pr & CODE[codeAt]) != 0) codeAt++;
            else if ((pr & K_UP) != 0) codeAt = codeAt == 2 ? 2 : 1;
            else codeAt = 0;
            if (codeAt == CODE.length) {
                codeAt = 0;
                lFromTitle = false;
                openRoot(L_CHEAT, 0);
                return;
            }
        }
        if ((pr & (K_MENU | K_BACK)) != 0) {
            lFromTitle = false;
            openRoot(L_MAIN, 0);
            return;
        }
        if ((pr & K_OK) != 0) {
            int fx = px + (pdir == 2 ? -1 : (pdir == 3 ? 1 : 0));
            int fy = py + (pdir == 0 ? -1 : (pdir == 1 ? 1 : 0));
            int n = npcAt(fx, fy);
            if (n >= 0 && Story.NPC[n][6] != -1) {
                talkNpc(Story.NPC[n][6]);
                return;
            }
            interact();
            if (state != MAP) return;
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
                moveCd = WALK;
            }
        }
        if (state == MAP) updateEntities(dt);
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

    private void talkNpc(int code) {
        if (code >= 0) {
            runScript(code, MAP);
        } else if (code == -200) {
            if (st == 2 && qs[15] == 1) {
                runScript(Story.S_ASSAULT, MAP);
                String ht = Quests.GNAME[2] + "|";
                String[] pre = {ht + "Em đến rồi. Việc tập luyện thế nào?",
                    "Tuấn|Em mạnh hơn rồi ạ... nhưng em vẫn hơi sợ.",
                    ht + "Sợ cũng được. Điều gì làm em lo nhất?",
                    "Tuấn|Em sợ không bảo vệ nổi mọi người.",
                    ht + "Em không chiến đấu một mình đâu.",
                    "Tuấn|Vâng... em sẽ cố hết sức."};
                String[] all = new String[pre.length + script.length - sp + 1];
                System.arraycopy(pre, 0, all, 0, pre.length);
                all[pre.length] = cutName + "|" + cutText;
                System.arraycopy(script, sp, all, pre.length + 1, script.length - sp);
                script = all;
                sp = 0;
                nextLine();
            }
            else if (st == 2) runScript(Story.S_HT_IDLE, MAP);
            else runScript(Story.S_T_HT, MAP);
        } else if (code <= -100) {
            lFromTitle = false;
            openRoot(L_NPC, -100 - code);
        }
    }

    /** Lý do không vào được bản đồ mapId (null nếu vào được). */
    private String blockReason(int mapId) {
        if (mapId == WorldMap.VILLAGE && st < 2) return "Chưa thể rời trường lúc này.";
        if (mapId == 5) {
            if (st < 4) return "Chưa đến lúc vào hang.";
            if (st == 4 && qs[16] != 3) return "Hãy hoàn thành nhiệm vụ của Trưởng thôn trước!";
        }
        return null;
    }

    private void tryMove(int dx, int dy) {
        int nx = px + dx, ny = py + dy;
        if (map.blocked(nx, ny) || npcAt(nx, ny) >= 0) return;
        px = nx;
        py = ny;
        walkT = WALK;
        mdx = dx;
        mdy = dy;
        stepN++;
        pickUp();
        int tile = map.t[ny][nx];
        if (tile == WorldMap.PORTAL) {
            int[] pt = map.portalAt(nx, ny);
            if (pt != null) {
                String why = blockReason(pt[2]);
                if (why != null) {
                    toast(why);
                    px -= dx;
                    py -= dy;
                    walkT = 0;
                    return;
                }
                if (pt[2] == 5 && st == 4) {
                    runScript(Story.S_GOLAIR, MAP);
                    return;
                }
                warp(pt[2], pt[3], pt[4]);
                toast(map.name);
                return;
            }
        }
        if (checkEvents()) return;
        if (tile == WorldMap.INN) toast("Nơi nghỉ: OK để hồi HP/MP");
        else if (tile == WorldMap.SHOP) toast("Cửa hàng: nhấn OK");
        else if (tile == WorldMap.TOWER) toast("Tháp thử thách: nhấn OK");
        else if (tile == WorldMap.PLAY) toast("Khu vui chơi: nhấn OK");
        else if (tile == WorldMap.ARENA) toast("Đấu trường: nhấn OK");
        if (state == MAP) checkContact();
    }

    private boolean checkEvents() {
        for (int i = 0; i < Story.EV.length; i++) {
            int[] e = Story.EV[i];
            if (e[0] == map.id && px >= e[1] && py >= e[2] && px <= e[3] && py <= e[4] && st >= e[5] && st <= e[6]) {
                if (e[7] == -1) runScript(Story.S_GEN1 + (st - 5), MAP);
                else runScript(e[7], MAP);
                return true;
            }
        }
        return false;
    }

    private void interact() {
        int tile = map.t[py][px];
        if (tile == WorldMap.INN) {
            healParty(100);
            if (autosave) saveGame();
            toast(autosave ? "Đã nghỉ ngơi và lưu game" : "Đã nghỉ ngơi: hồi đầy HP/MP");
        } else if (tile == WorldMap.BOARD) {
            board();
        } else if (nearWork()) {
            jobMini = true;
            mini = new MiniGame(Jobs.J[jobI][3]);
            held = 0;
            state = MINI;
        } else if (tile == WorldMap.SHOP) {
            lFromTitle = false;
            openRoot(L_SHOP, 0);
        } else if (tile == WorldMap.TOWER) {
            openRoot(L_PICK, 2);
        } else if (tile == WorldMap.ARENA) {
            openRoot(L_PICK, 1);
        } else if (tile == WorldMap.PLAY) {
            openRoot(L_PICK, 0);
        }
    }

    // ================================================================ quái chạy trên bản đồ

    private boolean roaming() {
        return st >= 2 && st != 3 && map.id != 0 && map.id != WorldMap.VILLAGE;
    }

    private void spawnEntities() {
        for (int i = 0; i < ME; i++) {
            eon[i] = false;
            ecd[i] = 0;
        }
        if (!roaming()) return;
        int n = Math.min(ME, 4 + map.w * map.h / 450);
        for (int i = 0; i < n; i++) placeEntity(i);
    }

    private void placeEntity(int i) {
        for (int k = 0; k < 60; k++) {
            int x = 1 + U.rnd(map.w - 2), y = 1 + U.rnd(map.h - 2);
            if (!map.walkable(x, y)) continue;
            if (Math.abs(x - px) + Math.abs(y - py) < 7) continue;
            if (npcAt(x, y) >= 0) continue;
            ex[i] = x;
            ey[i] = y;
            int r = U.rnd(100);
            en[i] = r < 50 ? 1 : (r < 85 ? 2 : 3);
            eidx[i] = U.rnd(3);
            ecd[i] = 200 + U.rnd(600);
            eon[i] = true;
            return;
        }
        ecd[i] = 3000; // thử lại sau
    }

    private boolean entityAt(int x, int y) {
        for (int i = 0; i < ME; i++) if (eon[i] && ex[i] == x && ey[i] == y) return true;
        return false;
    }

    private void updateEntities(int dt) {
        for (int i = 0; i < ME; i++) {
            if (!eon[i]) {
                if (ecd[i] > 0) {
                    ecd[i] -= dt;
                    if (ecd[i] <= 0) placeEntity(i);
                }
                continue;
            }
            ecd[i] -= dt;
            if (ecd[i] > 0) continue;
            ecd[i] = 450 + U.rnd(450);
            if (U.rnd(100) < 25) continue;
            int d = U.rnd(4);
            int nx = ex[i] + (d == 0 ? -1 : (d == 1 ? 1 : 0)), ny = ey[i] + (d == 2 ? -1 : (d == 3 ? 1 : 0));
            if (!map.walkable(nx, ny) || entityAt(nx, ny) || npcAt(nx, ny) >= 0) continue;
            ex[i] = nx;
            ey[i] = ny;
        }
        checkContact();
    }

    private void checkContact() {
        if (contactCd > 0 || state != MAP) return;
        for (int i = 0; i < ME; i++) {
            if (eon[i] && Math.abs(ex[i] - px) + Math.abs(ey[i] - py) <= 1) {
                startEntityBattle(i);
                return;
            }
        }
    }

    private void startEntityBattle(int i) {
        battleEntity = i;
        bKind = 0;
        rType = 2;
        Monster[] fs = Monster.encounter(map.id, Math.min(en[i], tuan.lv < 8 ? 2 : 3), tuan.lv);
        coopX2 = false;
        if (coopLeft > 0 && coopPartner >= 0) {
            nextTeam = new int[] {0, coopPartner};
            coopX2 = true;
        }
        if (!coopX2 && jobOn(2)) {
            nextTeam = new int[] {0, Jobs.J[jobI][3]};
            coopX2 = true;
        }
        startBattle(fs, -1, 0);
    }

    private int floorOf(int i) {
        return i == 0 ? towerFloor : heroFloor[i];
    }

    private void endMini() {
        if (jobMini) {
            jobMini = false;
            boolean ok = mini.best >= Jobs.J[jobI][2];
            if (ok) jobS = 2;
            toast(ok ? "Xong! Về Bảng việc nhận thưởng." : "Chưa đạt " + mini.best + "/" + Jobs.J[jobI][2] + ", thử lại.");
            mini = null;
            state = MAP;
            held = 0;
            return;
        }
        int exp = mini.best * 36, g = mini.best * 5;
        gold += g;
        roster[pick].addExp(exp);
        mini = null;
        state = MAP;
        held = 0;
        qCheck();
        toast("+" + exp + " EXP, +" + g + " vàng");
    }

    private boolean jobOn(int type) {
        return jobS == 1 && Jobs.J[jobI][0] == type;
    }

    private boolean nearWork() {
        return jobOn(1) && map.id == Jobs.J[jobI][1]
                && Math.abs(px - 8) + Math.abs(py - WorldMap.returnRow(map.id) + 1) <= 1;
    }

    private void pickUp() {
        if (!jobOn(0) || map.id != Jobs.J[jobI][1]) return;
        for (int k = 0; k < 5; k++) {
            if ((jobP & (1 << k)) != 0 || px != 4 + 4 * k || py != WorldMap.returnRow(map.id) + (k % 2 == 0 ? -1 : 1)) continue;
            jobP |= 1 << k;
            toast("Nhặt được 1 món");
            if (jobP == 31) {
                jobS = 2;
                toast("Đủ rồi! Về Bảng việc nhận thưởng.");
            }
        }
    }

    private void board() {
        int[] j = Jobs.J[jobI];
        if (jobS == 0) {
            if (!jobDue()) {
                toast("Chưa có việc mới, hãy giúp mọi người trước.");
                return;
            }
            for (int i = 0; i < Quests.N; i++) {
                if ((i < 14 || i > 16) && (qs[i] == 1 || qs[i] == 2)) {
                    toast("Hãy xong nhiệm vụ đang làm trước!");
                    return;
                }
            }
            if (j[0] == 2 && st > 4) {
                jobI = (jobI + 1) % Jobs.J.length;
                jobsDone++;
                toast("Việc này không còn, xem việc khác.");
                return;
            }
            jobS = 1;
            jobP = 0;
            String s = Jobs.STORY[jobI];
            String[] talk = new String[4];
            for (int i = 0; i < 4; i++) {
                int k = s.indexOf('~');
                talk[i] = ((i & 1) == 0 ? Quests.GNAME[7] : "Tuấn") + "|" + (k < 0 ? s : s.substring(0, k));
                s = s.substring(k + 1);
            }
            say(talk);
        } else if (jobS == 1) {
            int n = j[0] == 2 ? jobP : 0;
            if (j[0] == 0) for (int k = 0; k < 5; k++) n += (jobP >> k) & 1;
            toast(Jobs.TITLE[jobI] + " " + n + "/" + j[2]);
        } else {
            int g = (60 + jobI * 20) * 3 / 4, exp = 80 + tuan.lv * 15;
            gold += g;
            shareExp(exp * 9 / 10);
            jobS = 0;
            jobI = (jobI + 1) % Jobs.J.length;
            jobsDone++;
            qCheck();
            reward = new String[] {"+" + (exp * 9 / 10) + " EXP", "+" + g + " vàng"};
            rewardT = 0;
            say(new String[] {Quests.GNAME[7] + "|Việc làng xong xuôi cả rồi, cảm ơn cháu. Nhận lấy phần thưởng nhé."});
        }
    }

    private void shareExp(int e) {
        for (int i = 0; i < roster.length; i++) roster[i].addExp(i == 0 ? e : e * 8 / 10);
    }

    private void startTower() {
        int f = floorOf(pick) + 1;
        nextTeam = new int[] {pick};
        bKind = 1;
        battleEntity = -1;
        rType = 1;
        rA = 2 + f;
        rB = 1 + f % 3;
        startBattle(Monster.wave(rA, rB), -1, 1);
    }

    private void startArena() {
        if (roster[pick].lv < 5) {
            toast("Đấu trường: cần đạt Lv5");
            return;
        }
        bKind = 2;
        battleEntity = -1;
        rType = 3;
        arLv = roster[pick].lv + 1 + U.rnd(3);
        nextTeam = new int[] {pick};
        startBattle(Monster.arena(arLv, arenaWins), -1, 1);
    }

    // ================================================================ nhiệm vụ

    /** Nhiệm vụ kế tiếp trong chuỗi (bỏ qua việc đã xong hoặc ngoài giai đoạn truyện). */
    private int nextQuest() {
        if (jobS != 0 || jobDue()) return -1; // đang đến lượt việc làng
        return nextNpcQuest();
    }

    private int doneCount() {
        int n = 0;
        for (int k = 0; k < Quests.ORDER.length; k++) if (qs[Quests.ORDER[k]] == 3) n++;
        return n;
    }

    /** Cứ 5 nhiệm vụ của NPC thì tới một việc ở Bảng việc làng. */
    private boolean jobDue() {
        if (jobsDone >= Jobs.J.length || st < 2) return false;
        return doneCount() >= (jobsDone + 1) * 5 || nextNpcQuest() < 0;
    }

    private boolean questActive() {
        for (int i = 0; i < Quests.N; i++) if ((i < 14 || i > 16) && (qs[i] == 1 || qs[i] == 2)) return true;
        return false;
    }

    private int nextNpcQuest() {
        for (int k = 0; k < Quests.ORDER.length; k++) {
            int i = Quests.ORDER[k];
            if (qs[i] != 3 && st >= Quests.Q[i][5] && st <= Quests.Q[i][6]) return i;
        }
        return -1;
    }

    private String[] reward; // bảng phần thưởng đang hiện
    private int rewardT;

    private void drawReward(Graphics g) {
        int fh = font.getHeight(), bw = w * 3 / 4, bh = (reward.length + 1) * (fh + 3) + 14;
        int x = (w - bw) / 2, y = (h - bh) / 2;
        g.setColor(0x101040);
        g.fillRoundRect(x, y, bw, bh, 12, 12);
        g.setColor(0xFFDD33);
        g.drawRoundRect(x, y, bw, bh, 12, 12);
        g.setFont(font);
        g.drawString("PHẦN THƯỞNG", w / 2, y + 6, Graphics.TOP | Graphics.HCENTER);
        for (int i = 0; i < reward.length; i++) {
            int t = rewardT - 250 * (i + 1);
            if (t < 0) break;
            int hop = t < 200 ? (200 - t) / 16 : 0; // nảy lên
            g.setColor(t < 200 ? 0xFFFF88 : 0xFFFFFF);
            g.drawString(reward[i], w / 2, y + 8 + (i + 1) * (fh + 3) + hop, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private boolean qAvail(int i) {
        int[] q = Quests.Q[i];
        if (qs[i] != 0 || st < q[5] || st > q[6]) return false;
        if (i == 15 && qs[14] != 3) return false;
        if (i < 14 || i > 16) return i == nextQuest();
        if (i == 14) {
            for (int k = 0; k < Quests.N; k++) {
                if ((k < 14 || k > 16) && Quests.Q[k][5] <= 2 && Quests.Q[k][6] >= 2 && qs[k] != 3) return false;
            }
        }
        return true;
    }

    private String qProgress(int i) {
        int[] q = Quests.Q[i];
        int t = q[1];
        if (i == 16) return "Lv" + tuan.lv + "/" + qp[16] + ", vùng " + mapsDone() + "/14";
        if (t == Quests.T_LEVEL) return "Lv" + tuan.lv + "/" + q[2];
        if (i == 36) return "Lv" + tuan.lv + "/" + qp[36];
        if (t == Quests.T_TOWER) return "Tầng " + bestFloor() + "/" + q[2];
        if (t == Quests.T_REPORT) return "chưa báo cáo";
        return qp[i] + "/" + q[3] + (t == Quests.T_KILL || t == Quests.T_KILLMAP ? " trận" : "");
    }

    private String qReward(int i) {
        int[] q = Quests.Q[i];
        String s = "";
        if (q[7] > 0) s += " " + q[7] + "g";
        if (q[8] > 0) s += " " + q[8] + "EXP";
        if (q[9] > 0) s += " " + Items.NAME[q[9]];
        if (q[10] > 0) s += " " + q[11] + " mảnh " + Items.NAME[q[10]];
        if (q[12] > 0) s += " " + q[12] + " thuốc";
        return s.length() == 0 ? " (không)" : s;
    }

    private String qInfo(int i) {
        return Quests.DESC[i] + " Tiến độ: " + qProgress(i) + ". Thưởng:" + qReward(i);
    }

    private void qAccept(int i) {
        int[] q = Quests.Q[i];
        qs[i] = 1;
        qp[i] = 0;
        if (q[1] == Quests.T_COOP) {
            coopPartner = q[2];
            coopLeft = q[3];
            coopQuest = i;
        }
        qCheck();
        toast("Nhận nhiệm vụ: " + Quests.TITLE[i]);
    }

    /** Kiểm tra các nhiệm vụ đạt cấp / đạt tầng / đấu trường. */
    private void qCheck() {
        for (int i = 0; i < Quests.N; i++) {
            if (qs[i] != 1) continue;
            int[] q = Quests.Q[i];
            if (i == 16) {
                if (qp[16] > 0 && tuan.lv >= qp[16] && mapsDone() == 14) qs[16] = 2;
                continue;
            }
            if (i == 36) {
                if (qp[36] == 0) qp[36] = tuan.lv + 2;
                if (tuan.lv >= qp[36]) qs[36] = 2;
                continue;
            }
            if (q[1] == Quests.T_LEVEL && tuan.lv >= q[2]) qs[i] = 2;
            else if (q[1] == Quests.T_TOWER && bestFloor() >= q[2]) qs[i] = 2;
            else if (q[1] == Quests.T_ARENA && arenaWins >= q[3]) qs[i] = 2;
        }
    }

    private int bestFloor() {
        int f = towerFloor;
        for (int i = 1; i < 6; i++) f = Math.max(f, heroFloor[i]);
        return f;
    }

    private int mapsDone() {
        int n = 0;
        for (int i = 0; i < 14; i++) if (qp[i] >= 3) n++;
        return n;
    }

    private void qKill(int mapId) {
        if (qs[16] == 1) {
            for (int i = 0; i < 14; i++) if (Quests.Q[i][2] == mapId && qp[i] < 3) qp[i]++;
            qCheck();
        }
        for (int i = 0; i < Quests.N; i++) {
            if (qs[i] != 1) continue;
            int[] q = Quests.Q[i];
            if (q[1] == Quests.T_KILL || (q[1] == Quests.T_KILLMAP && q[2] == mapId)) {
                qp[i]++;
                if (qp[i] >= q[3]) qs[i] = 2;
            }
        }
    }

    private void qTurnIn(int i) {
        int[] q = Quests.Q[i];
        qs[i] = 3;
        String list = "";
        if (q[8] > 0) list += "+" + (q[8] * 9 / 10) + " EXP\n";
        if (q[7] > 0) list += "+" + (q[7] * 3 / 4) + " vàng\n";
        if (q[9] > 0) list += Items.NAME[q[9]] + " x1\n";
        if (q[10] > 0) list += "Mảnh " + Items.NAME[q[10]] + " x" + q[11] + "\n";
        if (q[12] > 0) list += "Thuốc x" + q[12] + "\n";
        int lines = 0;
        for (int k = 0; k < list.length(); k++) if (list.charAt(k) == '\n') lines++;
        reward = new String[lines];
        for (int k = 0; k < lines; k++) {
            int e = list.indexOf('\n');
            reward[k] = list.substring(0, e);
            list = list.substring(e + 1);
        }
        rewardT = 0;
        gold += q[7] * 3 / 4;
        if (q[9] > 0) gear[q[9]]++;
        if (q[10] > 0) frag[q[10]] += q[11];
        potions += q[12];
        if (q[8] > 0) shareExp(q[8] * 9 / 10);
        qCheck();
        toast("Hoàn thành: " + Quests.TITLE[i]);
    }

    /** wantState 0: có nhiệm vụ mới ("!"), 2: có nhiệm vụ chờ nhận thưởng ("?"). */
    private boolean giverHas(int g, int wantState) {
        for (int i = 0; i < Quests.N; i++) {
            if (Quests.Q[i][0] != g) continue;
            if (wantState == 0 && qAvail(i)) return true;
            if (wantState == 2 && qs[i] == 2) return true;
        }
        return false;
    }

    // ================================================================ danh sách / menu

    private void add(String s, boolean on, int id) {
        if (lN >= lItems.length) return;
        lItems[lN] = s;
        lOn[lN] = on;
        lId[lN] = id;
        lN++;
    }

    private boolean heroAvail(int i) {
        if (i == 0) return true;
        if (i == 1) return st < 4 || st >= 11;
        return st >= 1 && st <= 10;
    }

    /** Mở danh sách gốc (xóa ngăn xếp quay lại). */
    private void openRoot(int type, int arg) {
        stN = 0;
        openList(type, arg);
    }

    /** Mở danh sách con: nút Back quay về danh sách hiện tại. */
    private void openChild(int type, int arg) {
        if (stN < stT.length) {
            stT[stN] = lType;
            stA[stN] = lArg;
            stN++;
        }
        openList(type, arg);
    }

    private void listBack() {
        if (lType == L_TITLE) return;
        if (stN > 0) {
            stN--;
            openList(stT[stN], stA[stN]);
        } else if (lFromTitle) {
            lFromTitle = false;
            openRoot(L_TITLE, 0);
        } else {
            state = MAP;
        }
    }

    private void openList(int type, int arg) {
        lType = type;
        lArg = arg;
        lN = 0;
        lSel = 0;
        lTop = 0;
        lTitle = "";
        state = (type == L_TITLE) ? TITLE : LIST;
        switch (type) {
            case L_TITLE:
                add("Chơi tiếp", hasSave, 0);
                add("Chơi mới", true, 1);
                add("Hướng dẫn", true, 6);
                add("Cài đặt", true, 4);
                add("Thoát", true, 5);
                break;
            case L_MAIN:
                lTitle = "Menu";
                add("Tiếp tục", true, 0);
                add("Trạng thái", true, 1);
                add("Túi đồ", true, 2);
                add("Nhiệm vụ", true, 3);
                add("Map (đi bằng vàng)", hubOpen(), 4);
                add("Cửa hàng", hubOpen(), 5);
                add("Lưu game", true, 6);
                add("Cài đặt", true, 7);
                add("Về menu chính", true, 8);
                add("Thoát game", true, 9);
                break;
            case L_STATUS:
                lTitle = "Trạng thái";
                for (int i = 0; i < roster.length; i++) if (heroAvail(i)) add(roster[i].name + " Lv" + roster[i].lv, true, i);
                break;
            case L_BAG:
                lTitle = "Túi đồ";
                if (potions > 0) add("Thuốc HP x" + potions, true, -1);
                if (mpots > 0) add("Thuốc MP x" + mpots, true, -2);
                for (int i = 1; i < Items.N; i++) if (gear[i] > 0 || frag[i] > 0) add(Items.NAME[i], true, i);
                if (lN == 0) add("(túi trống)", false, 0);
                break;
            case L_BAGHERO:
                lTitle = "Dùng cho ai?";
                for (int i = 0; i < roster.length; i++) {
                    if (heroAvail(i)) add(roster[i].name + " Lv" + roster[i].lv + "  " + roster[i].hp + "/" + roster[i].maxHp, true, i);
                }
                break;
            case L_SHOP:
                lTitle = "Cửa hàng   Vàng: " + gold;
                add("Thuốc HP 20g", true, -1);
                add("Thuốc MP 25g", true, -2);
                for (int i = 1; i < Items.N; i++) {
                    if (Items.PRICE[i] > 0) add(Items.NAME[i] + " " + Items.PRICE[i] + "g  Lv" + Items.REQ[i], true, i);
                }
                break;
            case L_SMITH:
                lTitle = "Thợ rèn   Vàng: " + gold;
                for (int k = 0; k < Items.CRAFT.length; k++) {
                    int id = Items.CRAFT[k];
                    add(Items.NAME[id] + "  mảnh " + frag[id] + "/" + Items.FRAG[id] + "  " + Items.FEE[id] + "g", true, id);
                }
                break;
            case L_TRAVEL:
                lTitle = "Map   Vàng: " + gold + "  (phí " + TRAVEL_COST + "g)";
                for (int i = 0; i < WorldMap.GATE_MAP.length; i++) {
                    int m = WorldMap.GATE_MAP[i];
                    boolean locked = (m == 5 && st < 5);
                    add(WorldMap.NAME[m] + (locked ? " (khóa)" : ""), hubOpen() && !locked, m);
                }
                add("Về Làng quê", hubOpen() && map != null && map.id != WorldMap.VILLAGE, WorldMap.VILLAGE);
                break;
            case L_SET:
                lTitle = "Cài đặt";
                add("Tốc độ trận đánh: " + (speed == 0 ? "Chậm" : (speed == 1 ? "Vừa" : "Nhanh")), true, 0);
                add("Tự lưu khi nghỉ ở nhà: " + (autosave ? "Bật" : "Tắt"), true, 1);
                add("Xóa dữ liệu lưu", hasSave, 2);
                add("Nhạc nền: " + (Sound.on ? "Bật" : "Tắt"), true, 4);
                add("Tiếng động: " + (Sound.fx ? "Bật" : "Tắt"), true, 5);
                add("Quay lại", true, 3);
                break;
            case L_NPC:
                lTitle = Quests.GNAME[arg];
                for (int i = 0; i < Quests.N; i++) {
                    if (Quests.Q[i][0] != arg || qs[i] == 3) continue;
                    if (qs[i] == 0 && qAvail(i)) add("[!] " + Quests.TITLE[i], true, i);
                    else if (qs[i] == 1) add("[..] " + Quests.TITLE[i] + " " + qProgress(i), true, i);
                    else if (qs[i] == 2) add("[?] " + Quests.TITLE[i] + " - nhận thưởng", true, i);
                }
                if (arg == Quests.G_SMITH) add("Rèn đồ bằng mảnh ghép", true, -1);
                add("Nói chuyện", true, -2);
                add("Quay lại", true, -3);
                break;
            case L_CHEAT:
                lTitle = "Cheat (test)";
                String[] cheats = {"+1 cấp", "+5 cấp", "+10000 vàng", "Đủ đồ + mảnh", "+99 thuốc", "Xong nhiệm vụ đang làm", "Đóng"};
                for (int i = 0; i < cheats.length - 1; i++) add(cheats[i], true, i);
                for (int i = 0; i < roster.length; i++) { // tăng cấp từng đồng đội
                    Hero r = roster[i];
                    if (r == null || r == tuan) continue;
                    add(r.name + " (Lv" + r.lv + ") +1 cấp", true, 100 + i);
                    add(r.name + " (Lv" + r.lv + ") +5 cấp", true, 200 + i);
                }
                add(cheats[cheats.length - 1], true, cheats.length - 1);
                break;
            case L_PICK:
                lTitle = "Chọn nhân vật";
                for (int i = 0; i < roster.length; i++) {
                    if (i == 1 && st > 2) continue;
                    add(roster[i].name + " Lv" + roster[i].lv + (arg == 2 ? " - tầng " + (floorOf(i) + 1) : ""), true, i);
                }
                break;
            case L_HELP:
                lTitle = "Hướng dẫn";
                String[] help = {"Di chuyển: D-pad / 2468 / WASD", "Chọn, nói chuyện: OK / 5 / E",
                    "Quay lại: Back / # / Q", "Dấu ! : có nhiệm vụ mới", "Dấu ? : đến nhận thưởng"};
                for (int i = 0; i < help.length; i++) add(help[i], true, i);
                break;
            case L_GAMES:
                lTitle = "Khu vui chơi";
                for (int i = 0; i < 4; i++) add(MiniGame.NAME[i], true, i);
                break;
            case L_JOURNAL:
                lTitle = "Nhiệm vụ";
                if (qs[16] == 1) {
                    add("Đạt Lv" + qp[16] + " (hiện Lv" + tuan.lv + ")", true, 16);
                    for (int i = 0; i < 14; i++) add("Quái " + Quests.TITLE[i] + " " + qp[i] + "/3", true, 16);
                }
                for (int i = 0; i < Quests.N; i++) {
                    if (qs[i] == 1 && i != 16) add(Quests.TITLE[i] + " " + qProgress(i), true, i);
                    else if (qs[i] == 2) add("[xong] " + Quests.TITLE[i], true, i);
                }
                if (lN == 0) add("(chưa có nhiệm vụ)", false, -1);
                break;
        }
    }

    private void refresh() {
        int keep = lSel, top = lTop;
        openList(lType, lArg);
        lSel = clamp(keep, 0, Math.max(0, lN - 1));
        lTop = top;
        moveSel(0);
    }

    private void updateList(int pr) {
        if ((pr & K_BACK) != 0 || ((pr & K_MENU) != 0 && lType != L_TITLE)) {
            listBack();
            return;
        }
        if (lN == 0) return;
        if ((pr & (K_UP | K_LEFT)) != 0) moveSel(-1);
        if ((pr & (K_DOWN | K_RIGHT)) != 0) moveSel(1);
        if ((pr & K_OK) != 0 && lOn[lSel]) listOk();
    }

    private void moveSel(int d) {
        lSel = (lSel + d + lN) % lN;
        int rows = listRows();
        if (lSel < lTop) lTop = lSel;
        if (lSel >= lTop + rows) lTop = lSel - rows + 1;
    }

    private int listRows() {
        int fh = font.getHeight();
        if (lType == L_TITLE) return 6;
        int infoH = 4 * fh + 10;
        int head = lType == L_BAG ? fh + 3 : 0;
        return Math.max(3, (h - (big.getHeight() + 12) - head - infoH - fh - 8) / (fh + 3));
    }

    private void listOk() {
        int id = lId[lSel];
        switch (lType) {
            case L_TITLE:
                if (id == 6) {
                    openChild(L_HELP, 0);
                    break;
                }
                if (id == 0 || id == 1) {
                    Image menu = Image.createImage(w, h);
                    Graphics mg = menu.getGraphics();
                    mg.setFont(font);
                    drawList(mg);
                    if (id == 0) loadGame();
                    else newGame();
                    if (state != TITLE && state != LIST) {
                        fadePix = Scenes.grab(menu, w, h);
                        fadeT = 0;
                    }
                } else if (id == 2 || id == 3) {
                    loadGame();
                    if (state == MAP) {
                        lFromTitle = true;
                        openRoot(id == 2 ? L_TRAVEL : L_SHOP, 0);
                    }
                } else if (id == 4) {
                    lFromTitle = true;
                    openRoot(L_SET, 0);
                } else {
                    running = false;
                    midlet.quit();
                }
                break;
            case L_MAIN:
                if (id == 0) state = MAP;
                else if (id == 1) openChild(L_STATUS, 0);
                else if (id == 2) openChild(L_BAG, 0);
                else if (id == 3) openChild(L_JOURNAL, 0);
                else if (id == 4) openChild(L_TRAVEL, 0);
                else if (id == 5) openChild(L_SHOP, 0);
                else if (id == 6) saveGame();
                else if (id == 7) openChild(L_SET, 0);
                else if (id == 8) {
                    hasSave = checkSave();
                    lFromTitle = false;
                    openRoot(L_TITLE, 0);
                } else {
                    running = false;
                    midlet.quit();
                }
                break;
            case L_BAG:
                if (id > 0 && gear[id] == 0) toast("Chưa có món này, nhờ Thợ rèn ghép mảnh.");
                else openChild(L_BAGHERO, id);
                break;
            case L_BAGHERO:
                useBagItem(lArg, id);
                break;
            case L_SHOP:
                buy(id);
                break;
            case L_SMITH:
                craft(id);
                break;
            case L_TRAVEL:
                travel(id);
                break;
            case L_SET:
                if (id == 4) {
                    Sound.on = !Sound.on;
                    refresh();
                    break;
                }
                if (id == 5) {
                    Sound.fx = !Sound.fx;
                    refresh();
                    break;
                }
                if (id == 0) speed = (speed + 1) % 3;
                else if (id == 1) autosave = !autosave;
                else if (id == 2) deleteSave();
                else {
                    listBack();
                    break;
                }
                saveSettings();
                refresh();
                break;
            case L_CHEAT:
                cheat(id);
                if (state != MAP) refresh();
                break;
            case L_PICK:
                pick = id;
                if (lArg == 0) openChild(L_GAMES, 0);
                else {
                    state = MAP;
                    if (lArg == 1) startArena();
                    else startTower();
                }
                break;
            case L_GAMES:
                mini = new MiniGame(id);
                held = 0;
                state = MINI;
                break;
            case L_NPC:
                npcChoose(id);
                break;
        }
    }

    private static final String[] TALK = {
        "Tuấn nhớ giữ sức nhé, tớ luôn đi bên cậu.",
        "Sức mạnh đi cùng trách nhiệm, em đừng quên bài học đó.",
        "Ngôi trường này từng qua nhiều sóng gió. Lần này cũng sẽ vậy.",
        "Đánh xong trận này nhớ bao tớ chầu chè đấy!",
        "Thấy gì khả nghi cứ báo ngay, đừng tự liều một mình.",
        "Bị thương thì đừng giấu, để chị băng lại cho.",
        "Ruộng nhà tôi bị quái giẫm nát cả, mong sớm được yên.",
        "Ta trông làng này bốn mươi năm, chưa thấy quái hung dữ thế.",
        "Thép tốt phải qua lửa đỏ. Người cũng vậy thôi!"};

    private void say(String[] lines) {
        state = MAP;
        runScript(Story.S_T_VILL, MAP);
        script = lines;
        sp = 0;
        nextLine();
    }

    private void cheat(int id) {
        if (id >= 100) {
            Hero r = roster[id % 100];
            r.setLevel(r.lv + (id >= 200 ? 5 : 1));
            qCheck();
            toast("Cheat OK - " + r.name + " Lv" + r.lv);
            return;
        }
        if (id == 0) tuan.setLevel(tuan.lv + 1);
        else if (id == 1) tuan.setLevel(tuan.lv + 5);
        else if (id == 2) gold += 10000;
        else if (id == 3) for (int i = 1; i < Items.N; i++) { gear[i]++; frag[i] += 15; }
        else if (id == 4) { potions += 99; mpots += 99; }
        else if (id == 5) {
            for (int i = 0; i < Quests.N; i++) if (i != 15 && qs[i] == 1) qs[i] = 2;
            if (jobS == 1) jobS = 2;
            coopPartner = -1;
            coopQuest = -1;
        } else { state = MAP; return; }
        qCheck();
        toast("Cheat OK - Tuấn Lv" + tuan.lv);
    }

    private void npcChoose(int id) {
        if (id == 16 && qs[16] != 3) {
            String tl = Quests.GNAME[7] + "|";
            if (qs[16] == 2 && qp[16] > 0) {
                qTurnIn(16);
                say(new String[] {tl + "Mọi người đã đến Hang yêu vương để chiến đấu rồi.",
                    "Tuấn|Mong mọi người không sao, cháu sẽ đến đó ngay!",
                    "|Nhiệm vụ cuối: đến Hang yêu vương tiêu diệt Yêu Vương."});
            } else if (qs[16] == 0 || qp[16] == 0) {
                for (int i = 0; i < 14; i++) qp[i] = 0;
                qp[16] = tuan.lv + 5;
                qs[16] = 1;
                say(new String[] {tl + "Muốn qua cổng Hang, cháu phải đạt Lv" + qp[16] + ".",
                    "Tuấn|Cháu đồng ý ạ.",
                    "@flash", "@flash",
                    "Loa cảnh báo|Mọi người đang tập trung tổng tấn công nên thiếu người bảo vệ!",
                    "@flash",
                    "Loa cảnh báo|Quái vật đang đồng loạt tấn công khắp cả nước, đề nghị mọi người rút vào hầm trú ẩn!",
                    "Tuấn|(Ta sẽ quét sạch bầy lũ này để bảo vệ mọi người trước khi tấn công Yêu Vương.)",
                    "|Nhiệm vụ cập nhật: đạt Lv" + qp[16] + " và thắng 3 trận quái ở mỗi vùng."});
            } else toast(qProgress(16));
            return;
        }
        if (id == 14 && qs[14] != 3) {
            qTurnIn(14);
            qs[15] = 1;
            say(new String[] {Quests.GNAME[7] + "|Cháu đã mạnh hơn nhiều, hãy đi báo cáo với thầy hiệu trưởng nhé.",
                "Tuấn|Vâng, cháu đi ngay ạ."});
            return;
        }
        if (id == -3) {
            state = MAP;
        } else if (id == -2) {
            state = MAP;
            runScript(Story.S_T_VILL, MAP);
            script = new String[] {Quests.GNAME[lArg] + "|" + TALK[lArg]};
            sp = 0;
            nextLine();
        } else if (id == -1) {
            openChild(L_SMITH, 0);
        } else if (qs[id] == 0) {
            for (int i = 0; i < Quests.N; i++) {
                if (i >= 14 && i <= 16) continue;
                if (qs[i] == 1 || qs[i] == 2) {
                    toast("Hãy xong và nhận thưởng nhiệm vụ cũ trước!");
                    return;
                }
            }
            if (jobS != 0) {
                toast("Hãy xong việc làng trước!");
                return;
            }
            qAccept(id);
            String s = Quests.STORY[id];
            String[] who = {Quests.GNAME[Quests.Q[id][0]], "Tuấn"};
            String[] talk = new String[4];
            for (int i = 0; i < 4; i++) {
                int k = s.indexOf('~');
                talk[i] = who[i & 1] + "|" + (k < 0 ? s : s.substring(0, k));
                s = s.substring(k + 1);
            }
            state = MAP;
            runScript(Story.S_T_VILL, MAP);
            script = talk;
            sp = 0;
            nextLine();
        } else if (qs[id] == 2) {
            qTurnIn(id);
            int giver = Quests.Q[id][0];
            state = MAP;
            runScript(Story.S_T_VILL, MAP);
            script = new String[] {Quests.GNAME[giver] + "|" + Quests.THANKS[giver]};
            sp = 0;
            nextLine();
        } else {
            toast(qInfo(id));
        }
    }

    private void useBagItem(int item, int hi) {
        Hero t = roster[hi];
        if (item == -1) {
            if (t.hp >= t.maxHp) {
                toast(t.name + " đầy máu rồi");
            } else {
                potions--;
                t.hp = Math.min(t.maxHp, t.hp + Math.max(60, t.maxHp * 30 / 100));
                toast(t.name + " hồi máu");
            }
        } else if (item == -2) {
            if (t.mp >= t.maxMp) {
                toast(t.name + " đầy MP rồi");
            } else {
                mpots--;
                t.mp = Math.min(t.maxMp, t.mp + Math.max(20, t.maxMp * 30 / 100));
                toast(t.name + " hồi MP");
            }
        } else {
            if (t.lv < Items.REQ[item]) {
                toast("Cần Lv" + Items.REQ[item] + " để mặc " + Items.NAME[item]);
                return;
            }
            gear[item]--;
            int old = t.equip(item);
            if (old > 0) gear[old]++;
            toast(t.name + " mang " + Items.NAME[item]);
        }
        listBack();
        refresh();
    }

    private void buy(int id) {
        int price = id == -1 ? 20 : (id == -2 ? 25 : Items.PRICE[id]);
        if (gold < price) {
            toast("Không đủ vàng!");
            return;
        }
        gold -= price;
        if (id == -1) potions++;
        else if (id == -2) mpots++;
        else gear[id]++;
        toast("Đã mua " + (id == -1 ? "Thuốc HP" : (id == -2 ? "Thuốc MP" : Items.NAME[id])));
        refresh();
    }

    private void craft(int id) {
        if (frag[id] < Items.FRAG[id]) {
            toast("Chưa đủ mảnh ghép!");
        } else if (gold < Items.FEE[id]) {
            toast("Không đủ vàng!");
        } else {
            frag[id] -= Items.FRAG[id];
            gold -= Items.FEE[id];
            gear[id]++;
            toast("Rèn xong: " + Items.NAME[id]);
        }
        refresh();
    }

    private void travel(int mapId) {
        if (gold < TRAVEL_COST) {
            toast("Không đủ vàng (cần " + TRAVEL_COST + "g)");
            return;
        }
        gold -= TRAVEL_COST;
        WorldMap m = getMap(mapId);
        state = MAP;
        lFromTitle = false;
        warp(mapId, m.spawnX, m.spawnY);
        toast(m.name);
    }

    /** Thông tin món đang chọn, hiện ở khung dưới. */
    private String listInfo() {
        if (lN == 0) return "";
        int id = lId[lSel];
        switch (lType) {
            case L_MAIN:
                return "Vàng: " + gold + "   Tuấn Lv" + tuan.lv + "   " + (map != null ? map.name : "");
            case L_STATUS: {
                Hero r = roster[id];
                String s = r.name + " Lv" + r.lv + "  HP " + r.hp + "/" + r.maxHp + "  MP " + r.mp + "/" + r.maxMp
                        + "  ATK " + (r.atk + r.bAtk) + "  DEF " + (r.def + r.bDef) + "  EXP " + r.exp + "/" + r.expNext
                        + ". Vũ khí: " + (r.wId > 0 ? Items.NAME[r.wId] : "-") + ". Áo: " + (r.aId > 0 ? Items.NAME[r.aId] : "-")
                        + ". Chiêu:";
                for (int i = 0; i < r.skillCount(); i++) s += " " + Hero.SKN[r.kind][i] + ";";
                return s;
            }
            case L_BAG:
                if (id == -1) return "Thuốc HP. Dùng cho một nhân vật.";
                if (id == -2) return "Thuốc MP. Dùng cho một nhân vật.";
                if (id == 0) return "";
                return Items.info(id);
            case L_BAGHERO: {
                Hero r = roster[id];
                String s = r.name + ": Vũ khí " + (r.wId > 0 ? Items.NAME[r.wId] : "-") + ", Áo " + (r.aId > 0 ? Items.NAME[r.aId] : "-")
                        + ". ATK " + (r.atk + r.bAtk) + ", DEF " + (r.def + r.bDef) + ", HP tối đa " + r.maxHp + ".";
                if (lArg > 0) s += " " + Items.info(lArg);
                return s;
            }
            case L_SHOP:
                if (id == -1) return "Thuốc HP.";
                if (id == -2) return "Thuốc MP.";
                return Items.info(id) + " Bạn đang có " + gear[id] + ".";
            case L_SMITH:
                return Items.info(id) + " Bạn có " + frag[id] + " mảnh. Mảnh nhận từ nhiệm vụ Thợ rèn, đấu trường và rơi từ quái.";
            case L_TRAVEL:
                return "Đi thẳng tới " + WorldMap.NAME[id] + " (" + TRAVEL_COST + " vàng).";
            case L_SET:
                if (id == 0) return "Tốc độ hoạt cảnh trong trận đánh. Bấm OK để đổi.";
                if (id == 1) return "Tự lưu game mỗi khi nghỉ ở nhà.";
                if (id == 2) return "Xóa toàn bộ dữ liệu lưu (không thể hoàn tác).";
                if (id == 4) return "Bật hoặc tắt nhạc nền.";
                if (id == 5) return "Bật hoặc tắt tiếng đánh, lên cấp.";
                return "";
            case L_NPC:
                if (id >= 0) return Quests.DESC[id] + (qs[id] == 0 ? " Thưởng:" + qReward(id) : " Tiến độ: " + qProgress(id));
                if (id == -1) return "Gom đủ mảnh ghép từ nhiệm vụ và quái, rồi mang đến đây để ghép đồ mạnh.";
                return "";
            case L_JOURNAL:
                return id >= 0 ? qInfo(id) : "";
        }
        return "";
    }

    // ================================================================ lưu / tải / cài đặt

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

    private void deleteSave() {
        try {
            RecordStore.deleteRecordStore("rpgsave");
        } catch (Exception e) {
        }
        hasSave = false;
        toast("Đã xóa dữ liệu lưu");
        refresh();
    }

    private void saveGame() {
        if (map == null || tuan == null) return;
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bo);
            o.writeInt(4);
            o.writeInt(st);
            o.writeInt(gold);
            o.writeInt(potions);
            o.writeInt(mpots);
            o.writeInt(towerFloor);
            o.writeInt(arenaWins);
            o.writeInt(coopPartner);
            o.writeInt(coopLeft);
            o.writeInt(coopQuest);
            for (int i = 0; i < Items.N; i++) {
                o.writeInt(gear[i]);
                o.writeInt(frag[i]);
            }
            for (int i = 0; i < 37; i++) {
                o.writeInt(qs[i]);
                o.writeInt(qp[i]);
            }
            o.writeInt(map.id);
            o.writeInt(px);
            o.writeInt(py);
            for (int i = 0; i < roster.length; i++) roster[i].write(o);
            for (int i = 0; i < 6; i++) o.writeInt(heroFloor[i]);
            o.writeInt(jobI);
            o.writeInt(jobS);
            o.writeInt(jobP);
            for (int i = 37; i < Quests.N; i++) {
                o.writeInt(qs[i]);
                o.writeInt(qp[i]);
            }
            o.writeInt(jobsDone);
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
            if (in.readInt() != 4) {
                hasSave = false;
                toast("Dữ liệu cũ, hãy chơi mới");
                openRoot(L_TITLE, 0);
                return;
            }
            st = in.readInt();
            gold = in.readInt();
            potions = in.readInt();
            mpots = in.readInt();
            towerFloor = in.readInt();
            arenaWins = in.readInt();
            coopPartner = in.readInt();
            coopLeft = in.readInt();
            coopQuest = in.readInt();
            for (int i = 0; i < Items.N; i++) {
                gear[i] = in.readInt();
                frag[i] = in.readInt();
            }
            for (int i = 37; i < Quests.N; i++) qs[i] = qp[i] = 0;
            for (int i = 0; i < 37; i++) {
                qs[i] = in.readInt();
                qp[i] = in.readInt();
            }
            int mid = in.readInt();
            int x = in.readInt();
            int y = in.readInt();
            for (int i = 0; i < roster.length; i++) {
                roster[i] = Hero.make(i);
                roster[i].read(in);
            }
            heroFloor = new int[6];
            jobI = jobS = jobP = 0;
            jobsDone = -1;
            try {
                for (int i = 0; i < 6; i++) heroFloor[i] = in.readInt();
                jobI = in.readInt();
                jobS = in.readInt();
                jobP = in.readInt();
                for (int i = 37; i < Quests.N; i++) {
                    qs[i] = in.readInt();
                    qp[i] = in.readInt();
                }
                jobsDone = in.readInt();
            } catch (Exception old) {
                // save cũ chưa có tiến trình tháp riêng
            }
            if (jobsDone < 0) jobsDone = Math.min(Jobs.J.length, doneCount() / 5);
            tuan = roster[0];
            if (qs[16] == 1) qp[16] = Math.min(qp[16], tuan.lv + 5);
            love = false;
            lastLost = false;
            nextTeam = null;
            coopX2 = false;
            pdir = 1;
            lFromTitle = false;
            state = MAP;
            warp(mid, x, y);
            toast("Đã tải game");
        } catch (Exception e) {
            hasSave = false;
            toast("Không tải được dữ liệu");
            openRoot(L_TITLE, 0);
        }
    }

    private void saveSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgset", true);
            byte[] b = new byte[] {(byte) speed, (byte) (autosave ? 1 : 0)};
            if (rs.getNumRecords() == 0) rs.addRecord(b, 0, 2);
            else rs.setRecord(1, b, 0, 2);
            rs.closeRecordStore();
        } catch (Exception e) {
        }
    }

    private void loadSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgset", false);
            byte[] b = rs.getRecord(1);
            rs.closeRecordStore();
            speed = clamp(b[0], 0, 2);
            autosave = b[1] != 0;
        } catch (Exception e) {
        }
    }

    // ================================================================ hội thoại / kịch bản

    private void runScript(int id, int ret) {
        script = Story.S[id];
        sp = 0;
        cutReturn = ret;
        cutBg = 0;
        cutImg = 0;
        Scenes.bigBoss = false;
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

    /** Cấp đợt quái trong kịch bản: lv = 0 nghĩa là cấp trung bình của đội sắp đánh + 1. */
    private int waveLevel(int lv) {
        if (lv > 0) return lv;
        if (nextTeam == null) return Math.max(1, tuan.lv);
        int s = 0;
        for (int i = 0; i < nextTeam.length; i++) s += roster[nextTeam[i]].lv;
        return Math.max(1, s / nextTeam.length + 1);
    }

    private void exec(String c) {
        String[] a = parts(c);
        String cmd = a[0];
        if (cmd.equals("flash")) {
            flashT = 420;
        } else if (cmd.equals("bg")) {
            cutBg = toInt(a[1]);
        } else if (cmd.equals("form")) {
            Scenes.bigBoss = true;
        } else if (cmd.equals("img")) {
            cutImg = toInt(a[1]);
            imgT = 0;
            if (cutImg == 7) Sound.sfx(6);
        } else if (cmd.equals("map")) {
            warp(toInt(a[1]), toInt(a[2]), toInt(a[3]));
        } else if (cmd.equals("st")) {
            st = toInt(a[1]);
            if (map != null) spawnEntities();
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
        } else if (cmd.equals("qdone")) {
            qs[toInt(a[1])] = 3;
        } else if (cmd.equals("autoequip")) {
            Hero t = roster[toInt(a[1])];
            for (int i = 1; i < Items.N; i++) {
                if (gear[i] > 0 && t.lv >= Items.REQ[i]) {
                    gear[i]--;
                    int old = t.equip(i);
                    if (old > 0) gear[old]++;
                }
            }
        } else if (cmd.equals("iflost")) {
            if (lastLost) {
                script = Story.S[toInt(a[1])];
                sp = 0;
            }
        } else if (cmd.equals("battle")) {
            script = null;
            bKind = 0;
            battleEntity = -1;
            rType = 0;
            rA = toInt(a[1]);
            Monster.lairLv = tuan.lv;
            // Yêu Vương ở sân trường: cấp trung bình của bốn người cộng 10
            Monster.yvLv = (roster[3].lv + roster[2].lv + roster[1].lv + roster[5].lv) / 4 + 10;
            startBattle(Monster.group(rA), toInt(a[2]), a.length > 3 ? toInt(a[3]) : 0);
        } else if (cmd.equals("wave")) {
            script = null;
            bKind = 0;
            battleEntity = -1;
            rType = 1;
            rA = st == 4 ? tuan.lv : waveLevel(toInt(a[1]));
            rB = toInt(a[2]);
            startBattle(Monster.wave(rA, rB), toInt(a[3]), a.length > 4 ? toInt(a[4]) : 0);
        } else if (cmd.equals("ending")) {
            script = null;
            state = END;
            endStep = 0;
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
        return (hr == tuan && love) ? a * 7 / 5 : a;
    }

    private int defOf(Hero hr) {
        int d = hr.def + hr.bDef;
        return (hr == tuan && love) ? d * 5 / 4 : d;
    }

    private int[] skd(Hero hr, int i) {
        return Hero.SKD[hr.kind][i];
    }

    private int skillCost(Hero hr, int i) {
        int c = skd(hr, i)[0];
        return (hr == tuan && love) ? Math.max(1, c / 2) : c;
    }

    private Hero[] buildTeam(int[] idx) {
        Hero[] t;
        if (idx != null) {
            t = new Hero[idx.length];
            for (int i = 0; i < idx.length; i++) t[i] = roster[idx[i]];
        } else {
            t = new Hero[] {tuan};
        }
        for (int i = 0; i < t.length; i++) if (t[i].hp <= 0) t[i].hp = 1;
        return t;
    }

    private Monster[] makeFoes() {
        if (rType == 0) return Monster.group(rA);
        if (rType == 1) return Monster.wave(rA, rB);
        if (rType == 3) return Monster.arena(arLv, arenaWins);
        return Monster.encounter(map.id, 1 + U.rnd(3), tuan.lv);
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
            int c1 = w * 62 / 100, c2 = w * 87 / 100;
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
        if (col == 0x44DD66) {
            Fx.heal(cx, top + 24);
            Sound.sfx(1);
        } else if (s.length() > 0 && (s.charAt(0) == '-' || Character.isDigit(s.charAt(0)))) {
            Fx.hit(cx, top + 24);
            Sound.sfx(0);
        }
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
        bTimer = ms * (speed == 0 ? 140 : (speed == 1 ? 100 : 60)) / 100;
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

    private boolean battleWon;
    private boolean[] bBlock = new boolean[4];

    private void startBattle(Monster[] fs, int next, int mode) {
        foes = fs;
        battleNext = next;
        lossMode = mode;
        bExplicit = (nextTeam != null);
        bt = buildTeam(nextTeam);
        nextTeam = null;
        for (int i = 0; i < 6; i++) {
            for (int k = 0; k < 4; k++) heroCd[i][k] = 0;
            heroStun[i] = false;
        }
        potBackup = potions;
        mpBackup = mpots;
        bPotAsk = false;
        bShield = 0;
        bRound = 0;
        bFoeIdx = 0;
        battleWon = false;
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
            for (int k = 0; k < 4; k++) heroCd[i][k] = 0;
            heroStun[i] = false;
        }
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
            case B_SKILL:
                updateSkillMenu(pr);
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
        for (int k = 0; k < 4; k++) {
            bBlock[k] = heroCd[a.kind][k] > 0;
            if (heroCd[a.kind][k] > 0) heroCd[a.kind][k]--;
        }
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
        if (battleEntity >= 0) {
            if (battleWon) {
                eon[battleEntity] = false;
                ecd[battleEntity] = 9000;
                contactCd = 900;
            } else {
                contactCd = 1800;
            }
        }
        battleEntity = -1;
        battleWon = false;
        bKind = 0;
        coopX2 = false;
        foes = null;
        moveCd = 250;
        lastLost = lost;
        for (int i = 0; i < roster.length; i++) if (roster[i].hp <= 0) roster[i].hp = 1;
        state = MAP;
        Sound.hush();
        if (leaveLair) {
            leaveLair = false;
            healParty(100);
            warp(6, 28, 12);
            return;
        }
        if (n >= 0) runScript(n, MAP);
    }

    // ---------------- menu / chọn mục tiêu của người chơi

    private void updateBattleMenu(int pr) {
        if ((pr & (K_LEFT | K_RIGHT)) != 0) bSel ^= 1;
        if ((pr & (K_UP | K_DOWN)) != 0) bSel ^= 2;
        if (bPotAsk) {
            if ((pr & K_BACK) != 0 || ((pr & K_OK) != 0 && bSel > 1)) {
                bPotAsk = false;
                bSel = 2;
            } else if ((pr & K_OK) != 0) {
                bMp = bSel == 1;
                if ((bMp ? mpots : potions) <= 0) banner("Hết loại thuốc này!", 900);
                else {
                    bPotAsk = false;
                    startTarget(2, 2);
                }
            }
            return;
        }
        if ((pr & K_OK) != 0) chooseOption(bSel);
    }

    private boolean canPotion() {
        return tuanIn() && (potions > 0 || mpots > 0) && !bSupportUsed;
    }

    private void chooseOption(int i) {
        switch (i) {
            case 0:
                startTarget(0, 1);
                break;
            case 1:
                bSkSel = 0;
                bPhase = B_SKILL;
                    skSeen = -1;
                break;
            case 2:
                if (!tuanIn()) banner("Chỉ dùng thuốc khi có Tuấn trong trận!", 1100);
                else if (potions <= 0 && mpots <= 0) banner("Hết thuốc rồi!", 900);
                else if (bSupportUsed) banner("Lượt này đã dùng thuốc rồi!", 1000);
                else {
                    bPotAsk = true;
                    bSel = 0;
                }
                break;
            default:
                if (st == 4 && foes[0].boss != 0) {
                    leaveLair = true;
                    banner("Rút lui khỏi Hang!", 900);
                    anim(900, A_EXIT);
                } else if (foes[0].boss != 0) banner("Không thể bỏ chạy lúc này!", 1000);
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

    /** Hiệu ứng cần chọn mục tiêu: 1 quái, 2 đồng đội, 0 không cần. */
    private int skillNeeds(int e) {
        if (e == Hero.E_SINGLE || e == Hero.E_STUN) return 1;
        if (e == Hero.E_HEAL) return 2;
        return 0;
    }

    private void updateSkillMenu(int pr) {
        Hero a = actor();
        int n = a.skillCount();
        if ((pr & K_BACK) != 0) {
            bPhase = B_MENU;
            return;
        }
        if ((pr & (K_LEFT | K_UP)) != 0) bSkSel = (bSkSel + n - 1) % n;
        if ((pr & (K_RIGHT | K_DOWN)) != 0) bSkSel = (bSkSel + 1) % n;
        if ((pr & K_OK) != 0) {
            int[] d = skd(a, bSkSel);
            if (bBlock[bSkSel]) {
                banner("Chiêu đang hồi, hãy chờ thêm lượt!", 1000);
            } else if (a.mp < skillCost(a, bSkSel)) {
                banner("Không đủ MP!", 900);
            } else {
                bSkill = bSkSel;
                int need = skillNeeds(d[2]);
                if (need == 0) execAction(1, -1);
                else startTarget(1, need);
            }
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
            int cnt = 0, best = -1;
            for (int i = 0; i < bt.length; i++) {
                if (!bt[i].alive()) continue;
                cnt++;
                if (best < 0 || bt[best].hp * 100 / bt[best].maxHp > bt[i].hp * 100 / bt[i].maxHp) best = i;
            }
            if (cnt <= 1) {
                execAction(act, Math.max(0, best));
                return;
            }
            bTarget = best;
        }
        bPhase = B_TARGET;
    }

    private void updateTarget(int pr) {
        if ((pr & K_BACK) != 0) {
            bPhase = (bAct == 1) ? B_SKILL : B_MENU;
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

    // ---------------- thực hiện hành động của người chơi

    private void execAction(int act, int tgt) {
        Hero a = actor();
        if (act == 0) {
            hitFoe(tgt, dmgCalc(atkOf(a), foes[tgt].def));
            afterHeroAction();
        } else if (act == 1) {
            int eff = skd(a, bSkill)[2];
            Sound.sfx(4);
            int[] o = new int[2];
            boolean ally = eff >= 4 && eff <= 6, all = eff == 2 || eff == 5 || eff == 8;
            int cnt = ally ? bt.length : foes.length;
            for (int i = 0; i < cnt; i++) {
                if (!all && i != Math.max(0, tgt)) continue;
                slot(ally, i, cnt, o);
                Fx.skill(eff, o[0], o[1] - 24);
            }
            doSkill(a, bSkill, tgt);
        } else {
            bSupportUsed = true;
            if (bMp) {
                mpots--;
                bt[tgt].mp = Math.min(bt[tgt].maxMp, bt[tgt].mp + Math.max(20, bt[tgt].maxMp * 30 / 100));
                banner(bt[tgt].name + " hồi MP", 900);
            } else {
                potions--;
                healHero(bt[tgt], Math.max(60, bt[tgt].maxHp * 30 / 100));
            }
            anim(700, A_MENU);
        }
    }

    private void afterHeroAction() {
        if (allFoesDead()) anim(800, A_WIN);
        else anim(700, A_NEXT);
    }

    private int skillDmg(Hero a, int power, Monster f) {
        return dmgCalc(atkOf(a) * power / 100, f.def);
    }

    private void doSkill(Hero a, int idx, int tgt) {
        int[] d = skd(a, idx);
        a.mp -= skillCost(a, idx);
        heroCd[a.kind][idx] = d[1];
        banner(Hero.SKN[a.kind][idx] + "!", 800);
        int power = d[3];
        // Sức Mạnh Tình Yêu: giảm sát thương chiêu để trận cuối căng thẳng hơn
        if (a == tuan && love) power = power * 70 / 100;
        switch (d[2]) {
            case Hero.E_SINGLE:
                hitFoe(tgt, skillDmg(a, power, foes[tgt]));
                break;
            case Hero.E_ALL:
                for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) hitFoe(i, skillDmg(a, power, foes[i]));
                break;
            case Hero.E_BLEED:
                for (int i = 0; i < foes.length; i++) {
                    if (foes[i].hp <= 0) continue;
                    hitFoe(i, skillDmg(a, power, foes[i]));
                    foes[i].bleedLeft = 2;
                    foes[i].bleedDmg = Math.max(1, atkOf(a) * 30 / 100);
                }
                break;
            case Hero.E_HEAL:
                healHero(bt[tgt], (30 + a.lv * 10) * power / 100);
                break;
            case Hero.E_HEALALL:
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) healHero(bt[i], (30 + a.lv * 10) * power / 100);
                break;
            case Hero.E_SHIELD:
                bShield = Math.max(bShield, power);
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) floatHero(bt[i], "Giáp", 0x66CCFF);
                break;
            case Hero.E_STUN:
                hitFoe(tgt, skillDmg(a, power / 2, foes[tgt]));
                if (foes[tgt].rigged) {
                    floatFoe(tgt, "Vô hiệu", 0xCCCCCC);
                } else if (foes[tgt].hp > 0) {
                    foes[tgt].stun = 1;
                    floatFoe(tgt, "Choáng!", 0xFFFF66);
                }
                break;
            default: // E_STUNALL
                for (int i = 0; i < foes.length; i++) {
                    if (foes[i].hp <= 0) continue;
                    hitFoe(i, skillDmg(a, power / 2, foes[i]));
                    if (!foes[i].rigged && foes[i].hp > 0) {
                        foes[i].stun = 1;
                        floatFoe(i, "Choáng!", 0xFFFF66);
                    }
                }
                break;
        }
        afterHeroAction();
    }

    // ---------------- sát thương, hồi máu (kèm số nảy)

    private void hitFoe(int i, int d) {
        Monster f = foes[i];
        f.hp -= d;
        int floor = 0;
        if (f.boss == 6 && !love) floor = f.maxHp / 10;        // Yêu Vương Khổng Lồ: chưa có Sức Mạnh Tình Yêu thì không hạ được
        else if (f.rigged) floor = f.maxHp / 10;          // trận ép thua: còn 1/10 thì giữ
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
        if (foes[0].boss == 6 && !love && tuanIn() && bRound >= 5) {
            for (int i = 0; i < bt.length; i++) {
                if (bt[i].alive()) floatHero(bt[i], "-" + bt[i].hp, 0xFF4040);
                bt[i].hp = 0;
            }
            startLove();
            return;
        }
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
            if (bShield > 0) bShield = 0;
            proceed(A_ROUND);
            return;
        }
        int fi = bFoeIdx++;
        Monster f = foes[fi];
        // chảy máu
        if (f.bleedLeft > 0) {
            f.bleedLeft--;
            hitFoe(fi, f.bleedDmg);
            if (allFoesDead()) {
                anim(800, A_WIN);
                return;
            }
            if (f.hp <= 0) {
                anim(500, A_ENEMY);
                return;
            }
        }
        if (f.stun > 0) {
            f.stun--;
            floatFoe(fi, "Choáng!", 0xFFFF66);
            anim(650, A_ENEMY);
            return;
        }
        boolean useSk = false;
        if (f.cdLeft > 0) f.cdLeft--;
        else if (f.skill != Monster.SK_NONE && U.rnd(100) < 55) useSk = true;

        if (useSk) {
            f.cdLeft = f.skillCd;
            banner(f.skillName + "!", 900);
            if (f.skill == Monster.SK_HEAL) {
                int before = f.hp;
                f.hp = Math.min(f.maxHp, f.hp + f.maxHp / 5);
                floatFoe(fi, "+" + (f.hp - before), 0x44DD66);
            } else if (f.skill == Monster.SK_SWEEP) {
                for (int i = 0; i < bt.length; i++) {
                    if (bt[i].alive()) hitHero(bt[i], dmgCalc(f.atk * 9 / 10, defOf(bt[i])));
                }
            } else {
                Hero t = pickTarget();
                if (t != null) {
                    int mul = (f.skill == Monster.SK_HEAVY) ? 17 : 10;
                    hitHero(t, dmgCalc(f.atk * mul / 10, defOf(t)));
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
                hitHero(t, dmgCalc(fatk, defOf(t)));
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
        String m = "THẮNG!";
        Sound.sfx(3);
        if (ex > 0) m += "\nTuấn +" + ex + " EXP, đồng đội +" + ex * 8 / 10;
        if (gd > 0) m += "\n+" + gd + " vàng";
        for (int i = 0; i < roster.length && ex > 0; i++) {
            Hero r = roster[i];
            int amt = r == tuan ? ex : ex * 8 / 10;
            if (coopX2 && r != tuan) {
                for (int k = 0; k < bt.length; k++) if (bt[k] == r) amt = ex * 16 / 10;
            }
            int sc = r.skillCount();
            if (r.addExp(amt) > 0) {
                m += "\n" + r.name + " lên cấp " + r.lv + "!";
                Sound.sfx(2);
                if (r.skillCount() > sc) m += "\n" + r.name + " học chiêu " + Hero.SKN[r.kind][r.skillCount() - 1] + "!";
            }
        }
        if (foes[0].boss == 0) {
            int dp = 0;
            for (int i = 0; i < foes.length; i++) {
                if (U.rnd(100) < 12) dp++;
                if (tuan.lv >= 10 && U.rnd(100) < 8) {
                    int f = Items.dropFrag(tuan.lv);
                    if (f > 0) {
                        frag[f]++;
                        m += "\nNhặt mảnh " + Items.NAME[f];
                    }
                }
            }
            qKill(map.id);
            if (dp > 0) {
                potions += dp;
                m += "\nNhặt được " + dp + " thuốc";
            }
        }
        if (coopX2 && battleEntity >= 0 && coopQuest >= 0) {
            coopLeft--;
            qp[coopQuest]++;
            if (coopLeft <= 0) {
                qs[coopQuest] = 2;
                coopPartner = -1;
                coopQuest = -1;
                m += "\nHoàn thành nhiệm vụ cùng luyện!";
            }
        }
        if (jobOn(2) && battleEntity >= 0) {
            jobP++;
            if (jobP >= Jobs.J[jobI][2]) {
                jobS = 2;
                m += "\nXong việc làng!";
            }
        }
        if (bKind == 1) {
            if (pick == 0) towerFloor++;
            else heroFloor[pick]++;
            int g = 40 + 20 * floorOf(pick);
            gold += g;
            m += "\nTháp thử thách: lên tầng " + floorOf(pick) + " (+" + g + " vàng)";
        } else if (bKind == 2) {
            arenaWins++;
            int g = 100 + tuan.lv * 10;
            gold += g;
            m += "\nĐấu trường: +" + g + " vàng";
            int f = Items.dropFrag(tuan.lv + 10);
            if (f > 0) {
                frag[f]++;
                m += "\nNhận mảnh " + Items.NAME[f];
            }
        }
        qCheck();
        battleWon = true;
        waitOk(m, A_EXIT);
    }

    /** Tuấn gục trước Yêu Vương Khổng Lồ -> không gian tinh thần -> Sức Mạnh Tình Yêu. */
    private void startLove() {
        love = true;
        tuan.hp = tuan.maxHp;
        tuan.mp = tuan.maxMp;
        String refund = "";
        if (potions < potBackup || mpots < mpBackup) {
            potions = Math.max(potions, potBackup);
            mpots = Math.max(mpots, mpBackup);
            refund = " (Thuốc đã dùng được hoàn lại.)";
        }
        for (int k = 0; k < 4; k++) heroCd[0][k] = 0;
        if (refund.length() > 0) banner(refund.trim(), 1800);
        anim(1200, A_ROUND);
        runScript(Story.S_LOVE, BATTLE);
    }

    private void revive() {
        love = false;
        battleNext = -1;
        battleEntity = -1;
        battleWon = false;
        bKind = 0;
        coopX2 = false;
        foes = null;
        nextTeam = null;
        for (int i = 0; i < roster.length; i++) {
            Hero r = roster[i];
            r.hp = Math.max(1, r.maxHp / 2);
            r.mp = r.maxMp / 2;
        }
        if (st <= 1) warp(1, 10, 10);
        else if (st <= 4) warp(WorldMap.VILLAGE, 28, 12);
        else if (st <= 10) warp(5, 2, 6);
        else warp(0, 5, 6);
        state = MAP;
        toast("Bạn tỉnh lại.");
    }

    // ================================================================ vẽ

    private void render() {
        Graphics g = getGraphics();
        g.setFont(font);
        switch (state) {
            case TITLE: case LIST: drawList(g); break;
            case MAP:
                drawMap(g);
                if (reward != null) drawReward(g);
                break;
            case MINI: mini.draw(g, getWidth(), getHeight()); break;
            case BATTLE: drawBattle(g); break;
            case CUT: drawCut(g); break;
            case OVER: drawOver(g); break;
            case END: drawEnd(g); break;
        }
        if (fadePix != null) Scenes.blend(g, fadePix, w, h, Math.max(0, 255 - fadeT * 255 / FADE));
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

    /** Chữ số rất nhỏ (3x5 điểm ảnh) để ghi máu/MP trên thanh. */
    private void tiny(Graphics g, String s, int x, int y, int col) {
        g.setColor(col);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            int idx = ch == '/' ? 10 : ch - '0';
            if (idx < 0 || idx > 10) continue;
            String d = DIG[idx];
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 3; c++) {
                    if (d.charAt(r * 3 + c) == '1') g.fillRect(x + c, y + r, 1, 1);
                }
            }
            x += 4;
        }
    }

    private int tinyW(String s) {
        return s.length() * 4 - 1;
    }

    private int drawWrapped(Graphics g, String s, int x, int y, int maxW) {
        return drawWrappedMax(g, s, x, y, maxW, 99);
    }

    private int drawWrappedMax(Graphics g, String s, int x, int y, int maxW, int maxLines) {
        int fh = font.getHeight();
        String line = "";
        int i = 0, n = s.length(), lines = 0;
        while (i < n && lines < maxLines) {
            int sp2 = s.indexOf(' ', i);
            if (sp2 < 0) sp2 = n;
            String word = s.substring(i, sp2);
            String test = line.length() == 0 ? word : line + " " + word;
            if (font.stringWidth(test) > maxW && line.length() > 0) {
                g.drawString(line, x, y, TL);
                y += fh;
                lines++;
                line = word;
            } else {
                line = test;
            }
            i = sp2 + 1;
        }
        if (line.length() > 0 && lines < maxLines) {
            g.drawString(line, x, y, TL);
            y += fh;
        }
        return y;
    }

    // ---------------- danh sách / menu

    private void drawList(Graphics g) {
        int fh = font.getHeight();
        if (state == TITLE) {
            Title.draw(g, w, h, tick);
            g.setFont(big);
            g.setColor(0x1A0A2A);
            drawCenter(g, "THẾ GIỚI SONG SONG", 8);
            g.setColor(0xFFDD33);
            drawCenter(g, "THẾ GIỚI SONG SONG", 6);
            g.setFont(font);
            int y = h * 34 / 100, bw = w * 36 / 100, mx = w - bw - 4;
            g.setColor(0x1A1030);
            g.fillRect(mx, y - 6, bw, lN * (fh + 6) + 8);
            g.setColor(0xFFD866);
            g.drawRect(mx, y - 6, bw, lN * (fh + 6) + 8);
            for (int i = 0; i < lN; i++) {
                g.setColor(!lOn[i] ? 0x666666 : (i == lSel ? 0xFFDD33 : 0xFFFFFF));
                g.drawString((i == lSel ? "> " : "  ") + lItems[i], mx + 6, y + i * (fh + 6), TL);
            }
            if (toastTime > 0) {
                g.setColor(0xFFFF99);
                drawCenter(g, fit(toastMsg, w - 10), h * 32 / 100 - fh - 4);
            }
            return;
        }
        g.setColor(0x101828);
        g.fillRect(0, 0, w, h);
        g.setFont(big);
        g.setColor(0xFFDD33);
        g.drawString(fit(lTitle, w - 8), w / 2, 3, Graphics.TOP | Graphics.HCENTER);
        g.setFont(font);
        int top = big.getHeight() + 8;
        int infoH = 4 * fh + 10;
        int rows = listRows();
        int c1 = w - 90, c2 = w - 52;
        if (lType == L_BAG) {
            g.setColor(0xAADDFF);
            g.drawString("Vật phẩm", 7, top, TL);
            g.drawString("Có", c1 + 4, top, TL);
            g.drawString("Mảnh", c2 + 4, top, TL);
            top += fh + 3;
        }
        g.setColor(0x8888CC);
        g.drawRect(3, top - 2, w - 7, rows * (fh + 3) + 4);
        for (int i = lTop; i < lN && i < lTop + rows; i++) {
            int y = top + (i - lTop) * (fh + 3);
            g.setColor(!lOn[i] ? 0x666666 : (i == lSel ? 0xFFDD33 : 0xFFFFFF));
            g.drawString((i == lSel ? ">" : " ") + fit(lItems[i], lType == L_BAG ? c1 - 14 : w - 22), 7, y, TL);
            if (lType == L_BAG && lN > 0 && lOn[i]) {
                int id = lId[i];
                g.drawString("" + (id == -1 ? potions : (id == -2 ? mpots : gear[id])), c1 + 4, y, TL);
                String f = id <= 0 || Items.FRAG[id] == 0 ? "-" : frag[id] + "/" + Items.FRAG[id];
                g.drawString(f, c2 + 4, y, TL);
                g.setColor(0x334466);
                g.drawLine(4, y + fh + 1, w - 5, y + fh + 1);
                g.drawLine(c1, y, c1, y + fh + 2);
                g.drawLine(c2, y, c2, y + fh + 2);
            }
        }
        if (lTop > 0) g.fillTriangle(w - 14, top + 6, w - 8, top + 6, w - 11, top);
        if (lTop + rows < lN) g.fillTriangle(w - 14, top + rows * (fh + 3) - 6, w - 8, top + rows * (fh + 3) - 6, w - 11, top + rows * (fh + 3));
        int iy = top + rows * (fh + 3) + 6;
        g.setColor(0x8888CC);
        g.drawRect(3, iy, w - 7, infoH);
        g.setColor(0xAADDFF);
        drawWrappedMax(g, listInfo(), 7, iy + 4, w - 16, 4);
        g.setColor(0x999999);
        g.drawString("OK: chọn   Back: quay lại", 6, h - fh - 3, TL);
        if (toastTime > 0) {
            int tw = Math.min(w - 4, font.stringWidth(toastMsg) + 10);
            g.setColor(0x000000);
            g.fillRect((w - tw) / 2, h - fh * 2 - 10, tw, fh + 4);
            g.setColor(0xFFFF99);
            g.drawString(fit(toastMsg, w - 14), w / 2, h - fh * 2 - 8, Graphics.TOP | Graphics.HCENTER);
        }
    }

    // ---------------- bản đồ

    private void drawMap(Graphics g) {
        int mw = map.w * TS, mh = map.h * TS;
        int wk = walkT > 0 ? walkT : 0;
        int hx = px * TS - mdx * TS * wk / WALK, hy = py * TS - mdy * TS * wk / WALK;
        int camX = (mw <= w) ? -(w - mw) / 2 : clamp(hx + TS / 2 - w / 2, 0, mw - w);
        int camY = (mh <= h) ? -(h - mh) / 2 : clamp(hy + TS / 2 - h / 2, 0, mh - h);
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        int fh = font.getHeight();
        int x0 = Math.max(0, camX / TS), y0 = Math.max(0, camY / TS);
        int x1 = Math.min(map.w - 1, (camX + w) / TS), y1 = Math.min(map.h - 1, (camY + h) / TS);
        for (int ty = y0; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                drawTile(g, map.t[ty][tx], tx * TS - camX, ty * TS - camY, tx, ty);
            }
        }
        // cây và nhà vẽ sau nền để không bị ô bên cạnh che
        for (int ty = y0; ty <= Math.min(map.h - 1, y1 + 2); ty++) {
            for (int tx = Math.max(0, x0 - 1); tx <= Math.min(map.w - 1, x1 + 1); tx++) {
                int tl = map.t[ty][tx], ox = tx * TS - camX, oy = ty * TS - camY;
                if (tl == WorldMap.TREE) Decor.item(g, 15, ox - 8, oy - 20);
                else if (tl == WorldMap.INN) Decor.item(g, 13, ox - 16, oy - 26);
                else if (tl == WorldMap.SHOP) Decor.item(g, 14, ox - 16, oy - 26);
            }
        }
        Decor.scenery(g, map.id, map.w, map.h, camX, camY);
        Decor.draw(g, map.id, map.name, WorldMap.returnRow(map.id), camX, camY, font);
        for (int ty = y0; ty <= Math.min(map.h - 1, y1 + 2); ty++) {
            for (int tx = Math.max(0, x0 - 1); tx <= Math.min(map.w - 1, x1 + 1); tx++) {
                int tl = map.t[ty][tx], ox = tx * TS - camX, oy = ty * TS - camY;
                if (tl == WorldMap.TOWER) Decor.item(g, 21, ox - 8, oy - 28);
                else if (tl == WorldMap.ARENA) Decor.item(g, 22, ox - 12, oy - 16);
                else if (tl == WorldMap.BOARD) Decor.item(g, 23, ox - 8, oy - 16);
                else if (tl == WorldMap.PLAY) Decor.item(g, 24, ox - 8, oy - 16);
                else if (tl == WorldMap.PORTAL) {
                    int[] pt = map.portalAt(tx, ty);
                    int gx = clamp(tx * TS - 10, 0, map.w * TS - 36) - camX;
                    drawGate(g, gx, oy - 24, pt == null ? 0 : pt[2]);
                }
            }
        }
        // nhãn cổng và chế độ chơi trong làng
        if (map.id == WorldMap.VILLAGE) {
            for (int i = 0; i < WorldMap.GATE_MAP.length; i++) {
                int sx = WorldMap.GATE_X[i] * TS - camX, sy = WorldMap.GATE_Y[i] * TS - camY;
                if (sx < -40 || sx > w + 40 || sy < -20 || sy > h + 20) continue;
                g.setColor(GCOL[i]);
                g.fillRect(sx + 3, sy + 3, 10, 10);
                g.setColor(0x000000);
                g.drawRect(sx + 3, sy + 3, 9, 9);
                String nm = WorldMap.NAME[WorldMap.GATE_MAP[i]];
                int ty = WorldMap.GATE_Y[i] < 15 ? sy + TS + 1 : sy - fh - 26;
                g.setColor(0x000000);
                g.drawString(nm, sx + TS / 2 + 1, ty + 1, Graphics.TOP | Graphics.HCENTER);
                g.setColor(0xFFFFFF);
                g.drawString(nm, sx + TS / 2, ty, Graphics.TOP | Graphics.HCENTER);
            }
            drawLabel(g, "Nhà", 6, 8, camX, camY, fh);
            drawLabel(g, "Cửa hàng", 12, 8, camX, camY, fh);
            drawLabel(g, "Tháp thử thách", 46, 10, camX, camY, fh);
            drawLabel(g, "Đấu trường", 52, 10, camX, camY, fh);
        }
        if (map.id == WorldMap.VILLAGE) drawLabel(g, "Bảng việc", 34, 8, camX, camY, fh);
        if (jobS == 1 && map.id == Jobs.J[jobI][1] && Jobs.J[jobI][0] != 2) {
            int row = WorldMap.returnRow(map.id);
            if (Jobs.J[jobI][0] == 1) {
                g.setColor(0xFFDD33);
                g.drawString("! OK", 8 * TS - camX, (row - 1) * TS - camY, TL);
            } else {
                for (int k = 0; k < 5; k++) {
                    if ((jobP & (1 << k)) != 0) continue;
                    int sx = (4 + 4 * k) * TS - camX, sy = (row + (k % 2 == 0 ? -1 : 1)) * TS - camY;
                    g.setColor(0x000000);
                    g.fillRect(sx + 4, sy + 6, 9, 9);
                    g.setColor(((tick / 300) & 1) == 0 ? 0xFFEE55 : 0xFFFFFF);
                    g.fillRect(sx + 5, sy + 7, 7, 7);
                }
            }
        }
        // quái chạy trên bản đồ
        for (int i = 0; i < ME; i++) {
            if (!eon[i]) continue;
            int sx = ex[i] * TS - camX, sy = ey[i] * TS - camY;
            int col = Monster.colorOf(map.id, eidx[i]);
            Image mi = Sprites.monster(Monster.nameOf(map.id, eidx[i]), col, 24);
            int hop = ((tick / 300) + i) & 1;
            if (mi != null) {
                g.setColor(shadeColor(map.cFloor, -45));
                g.fillArc(sx - 1, sy + 11, 18, 6, 0, 360);
                g.drawImage(mi, sx - 4, sy - 9 - hop, TL);
            } else {
                g.setColor(col);
                g.fillArc(sx + 1, sy + 2, 14, 13, 0, 360);
            }
            if (en[i] > 1) {
                g.setColor(0xFFDD33);
                g.drawString("x" + en[i], sx + TS, sy - 2, TL);
            }
        }
        for (int i = 0; i < Story.NPC.length; i++) {
            if (!npcVisible(i)) continue;
            int[] n = Story.NPC[i];
            int sx = n[1] * TS - camX, sy = n[2] * TS - camY;
            drawPerson(g, sx, sy, n[3], 1);
        }
        Image hero = Sprites.person(0, pdir, walkT > WALK / 3 ? 1 + (stepN & 1) : 0);
        if (hero != null) g.drawImage(hero, hx - camX - 3, hy - camY - 17, TL);
        else drawChar(g, hx - camX, hy - camY, HBODY[0], HHAIR[0], pdir);

        for (int i = 0; i < Story.NPC.length; i++) {
            int[] n = Story.NPC[i];
            if (!npcVisible(i) || n[6] > -100 || n[6] <= -200) continue;
            int gv = -100 - n[6];
            boolean done = giverHas(gv, 2);
            if (done || giverHas(gv, 0)) drawMark(g, n[1] * TS - camX + 8, n[2] * TS - camY - 40 - ((tick / 250) & 1) * 3, done);
        }

        if (map.id == WorldMap.VILLAGE && (jobS == 2 || (jobS == 0 && jobDue() && !questActive()))) {
            drawMark(g, 34 * TS - camX + 8, 8 * TS - camY - 24 - ((tick / 250) & 1) * 3, jobS == 2);
        }
        Fx.weather(g, map.id, w, h, tick);
        g.setColor(0x000000);
        g.fillRect(0, 0, w, fh + 2);
        g.setColor(0xFFFFFF);
        g.drawString("Lv" + tuan.lv + " HP " + tuan.hp + "/" + tuan.maxHp + " MP " + tuan.mp + "/" + tuan.maxMp, 2, 1, TL);
        String right = gold + "g";
        if (coopLeft > 0) right = "Cùng luyện " + coopLeft + "  " + right;
        for (int i = 0; i < Quests.N; i++) {
            int[] q = Quests.Q[i];
            if (qs[i] != 1 || (i >= 14 && i <= 16)) continue;
            if (q[1] == Quests.T_KILL || q[1] == Quests.T_KILLMAP) right = "Còn " + (q[3] - qp[i]) + " trận  " + right;
            else if (q[1] == Quests.T_ARENA) right = "Còn " + Math.max(0, q[3] - arenaWins) + " trận  " + right;
        }
        if (jobS == 1) {
            int[] j = Jobs.J[jobI];
            if (j[0] == 2) right = "Còn " + (j[2] - jobP) + " trận  " + right;
            else if (j[0] == 0) {
                int left = j[2];
                for (int k = 0; k < 5; k++) left -= (jobP >> k) & 1;
                right = "Còn " + left + " món  " + right;
            }
        }
        g.drawString(right, w - 2, 1, Graphics.TOP | Graphics.RIGHT);

        if (toastTime > 0 && state != CUT) {
            int tw = Math.min(w - 4, font.stringWidth(toastMsg) + 10);
            g.setColor(0x000000);
            g.fillRect((w - tw) / 2, h - fh - 8, tw, fh + 4);
            g.setColor(0xFFFF99);
            g.drawString(fit(toastMsg, w - 14), w / 2, h - fh - 6, Graphics.TOP | Graphics.HCENTER);
        }
    }

    private void drawLabel(Graphics g, String s, int tx, int ty, int camX, int camY, int fh) {
        int sx = tx * TS - camX + TS / 2, sy = ty * TS - camY + TS + 1;
        if (sx < -50 || sx > w + 50 || sy < -20 || sy > h + 20) return;
        g.setColor(0x000000);
        g.drawString(s, sx + 1, sy + 1, Graphics.TOP | Graphics.HCENTER);
        g.setColor(0xFFFFFF);
        g.drawString(s, sx, sy, Graphics.TOP | Graphics.HCENTER);
    }

    private void drawTile(Graphics g, int tile, int sx, int sy, int tx, int ty) {
        int baseColor = (map.base == WorldMap.FLOOR) ? map.cFloor : map.cGrass;
        switch (tile) {
            case WorldMap.FLOOR: {
                // phiến đá so le, có cạnh sáng/tối và vết nứt
                g.setColor(shadeColor(map.cFloor, ((tx * 3 + ty * 5) & 3) * 4 - 6));
                g.fillRect(sx, sy, TS, TS);
                int cut = (ty & 1) == 0 ? 0 : 8;
                g.setColor(shadeColor(map.cFloor, -30));
                g.drawLine(sx, sy + 15, sx + 15, sy + 15);
                g.drawLine(sx + cut, sy, sx + cut, sy + 15);
                g.setColor(shadeColor(map.cFloor, 24));
                g.drawLine(sx + 1, sy, sx + 14, sy);
                if (((tx * 11 + ty * 7) & 7) == 0) {
                    g.setColor(shadeColor(map.cFloor, -40));
                    g.drawLine(sx + 4, sy + 5, sx + 8, sy + 9);
                    g.drawLine(sx + 8, sy + 9, sx + 12, sy + 8);
                    g.fillRect(sx + 11, sy + 3, 2, 2);
                }
                break;
            }
            case WorldMap.GRASS: {
                g.setColor(shadeColor(map.cGrass, ((tx * 7 + ty * 3) & 3) * 3 - 4));
                g.fillRect(sx, sy, TS, TS);
                int h = tx * 7 + ty * 13;
                for (int k = 0; k < 3; k++) {
                    int gx = sx + 2 + ((h + k * 5) % 11), gy = sy + 5 + ((h * 3 + k * 7) % 10);
                    g.setColor(shadeColor(map.cGrass, -28));
                    g.drawLine(gx, gy, gx - 2, gy - 3);
                    g.setColor(shadeColor(map.cGrass, 30));
                    g.drawLine(gx, gy, gx + 1, gy - 4);
                }
                if ((h & 15) == 5) {
                    g.setColor(0xFFFFFF);
                    g.fillRect(sx + 9, sy + 6, 3, 3);
                    g.setColor(0xFFCC22);
                    g.fillRect(sx + 10, sy + 7, 1, 1);
                }
                break;
            }
            case WorldMap.WALL:
                g.setColor(shadeColor(map.cBlock, -30));
                g.fillRect(sx, sy, TS, TS);
                for (int r = 0; r < 4; r++) {
                    for (int bx = (r & 1) == 0 ? 0 : -4; bx < TS; bx += 8) {
                        int x0 = Math.max(0, bx), bw = Math.min(TS, bx + 7) - x0;
                        g.setColor(map.cBlock);
                        g.fillRect(sx + x0, sy + r * 4, bw, 3);
                        g.setColor(shadeColor(map.cBlock, 30));
                        g.drawLine(sx + x0, sy + r * 4, sx + x0 + bw - 1, sy + r * 4);
                    }
                }
                break;
            case WorldMap.WATER: {
                g.setColor(shadeColor(map.cBlock, ((tx + ty) & 1) * 5));
                g.fillRect(sx, sy, TS, TS);
                int m = (tick / 250 + tx * 3 + ty * 5) & 7;
                g.setColor(shadeColor(map.cBlock, 40));
                g.drawLine(sx + m, sy + 4, sx + m + 4, sy + 4);
                g.drawLine(sx + 8 - m, sy + 11, sx + 13 - m, sy + 11);
                g.setColor(shadeColor(map.cBlock, 80));
                g.drawLine(sx + m + 1, sy + 3, sx + m + 2, sy + 3);
                break;
            }
            case WorldMap.TREE:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.PORTAL:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.INN:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.SHOP:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.TOWER:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.PLAY:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.BOARD:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
            case WorldMap.ARENA:
                g.setColor(baseColor);
                g.fillRect(sx, sy, TS, TS);
                break;
        }
    }

    /** Làm sáng (d > 0) hoặc tối (d < 0) một màu, không tràn kênh. */
    private static int shadeColor(int c, int d) {
        int r = clamp(((c >> 16) & 255) + d, 0, 255);
        int gr = clamp(((c >> 8) & 255) + d, 0, 255);
        int b = clamp((c & 255) + d, 0, 255);
        return (r << 16) | (gr << 8) | b;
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
        Image im = Sprites.person(NPCP[kind], 1, 0);
        if (im != null) {
            g.drawImage(im, sx - 3, sy - 17, TL);
            return;
        }
        drawChar(g, sx, sy, BODY[kind], HAIR[kind], dir);
        if (kind == 4) { // mũ cảnh sát
            g.setColor(0x111133);
            g.fillRect(sx + 3, sy, 10, 3);
        } else if (kind == 9) { // dấu thập y tá
            g.setColor(0xDD3333);
            g.fillRect(sx + 7, sy + 8, 2, 5);
            g.fillRect(sx + 5, sy + 10, 6, 1);
        } else if (kind == 8) { // tạp dề thợ rèn
            g.setColor(0x444444);
            g.fillRect(sx + 5, sy + 9, 6, 6);
        }
    }

    private void drawCut(Graphics g) {
        if (cutImg > 0) {
            Scenes.draw(g, cutImg, w, h, imgT);
            if ((cutImg == 7 && imgT < 3600) || (cutImg == 18 && imgT < 12800)) return; // chiếu hết clip mới hiện chữ
        } else if (cutBg == 1) {
            g.setColor(0x000000);
            g.fillRect(0, 0, w, h);
        } else if (cutReturn == BATTLE && foes != null) {
            drawBattle(g);
        } else {
            drawMap(g);
        }
        int fh = font.getHeight();
        int bh = Math.max(fh * 5 + 10, h * 40 / 100);
        if (cutImg > 0) bh = Math.max(84, fh * 5 + 8);
        boolean top = Scenes.topBox(cutImg);
        int by = top ? 0 : h - bh;
        Scenes.glassBox(g, by, w, bh);
        g.setColor(0xCCCCFF);
        g.drawRect(2, by + 2, w - 5, bh - 5);
        int y = by + 6;
        if (cutName.length() > 0) {
            g.setColor(0x000000);
            g.drawString(cutName, 9, y + 1, TL);
            g.setColor(0xFFDD33);
            g.drawString(cutName, 8, y, TL);
            y += fh + 2;
        }
        g.setColor(0x000000); // viền bóng để chữ rõ trên nền trong suốt
        drawWrapped(g, cutText, 9, y + 1, w - 18);
        g.setColor(0xFFFFFF);
        drawWrapped(g, cutText, 8, y, w - 18);
        if (((tick / 300) & 1) == 0) {
            g.setColor(0xFFDD33);
            g.fillTriangle(w - 18, by + bh - 14, w - 10, by + bh - 14, w - 14, by + bh - 8);
        }
        Scenes.portrait(g, cutName, cutText, cutImg, top ? bh + 80 : by);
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
        int human = Sprites.humanFor(f.name);
        int bob = ((tick / 450) + i) & 1;
        Image art = Scenes.foe(f.name);
        if (art != null) {
            s = art.getHeight();
            top = base - s;
        }
        Image im = art != null ? art : human >= 0 ? Sprites.personFight(human, s * 2 / 3, s, false) : Sprites.monster(f.name, f.color, s);
        if (im != null) {
            // côn đồ quay mặt sang phải (về phía đội ta)
            g.drawImage(im, cx - im.getWidth() / 2, top - bob, TL);
        } else {
            g.setColor(f.color);
            g.fillArc(cx - s / 2, top, s, s, 0, 360);
            g.setColor(0xFFFFFF);
            g.fillRect(cx - s / 4, top + s * 2 / 5, 5, 5);
            g.fillRect(cx + s / 4 - 5, top + s * 2 / 5, 5, 5);
            g.setColor(0x000000);
            g.fillRect(cx - s / 4 + 2, top + s * 2 / 5 + 2, 2, 2);
            g.fillRect(cx + s / 4 - 3, top + s * 2 / 5 + 2, 2, 2);
            g.drawLine(cx - s / 5, top + s * 3 / 4, cx + s / 5, top + s * 3 / 4);
        }
        // thanh máu + tên + cấp ngay trên đầu (cấp luôn hiện đủ, tên bị cắt bớt nếu quá dài)
        int maxW = foes.length == 1 ? w * 46 / 100 : (foes.length == 2 ? w * 21 / 100 : w * 28 / 100);
        int bw = Math.max(40, Math.min(maxW, s + 14));
        drawBar(g, cx - bw / 2, top - 8, bw, 5, f.hp, f.maxHp, 0xCC3333);
        String lvs = " Lv" + f.lv;
        String t = fit(f.name, foes.length == 1 ? w * 60 / 100 : w * 32 / 100);
        int ny = Math.max(fh, top - 10 - fh);
        g.setColor(0xFFDD66);
        g.drawString(lvs.trim(), cx - font.stringWidth(lvs.trim()) / 2, ny - fh, TL);
        g.setColor(0xFFFFFF);
        g.drawString(t, cx - font.stringWidth(t) / 2, ny, TL);
        if (f.stun > 0) {
            g.setColor(0xFFFF66);
            g.drawString("*", cx + bw / 2 + 2, top - 10 - fh, TL);
        }
        if (f.bleedLeft > 0) {
            g.setColor(0xFF4040);
            g.drawString("~", cx - bw / 2 - 8, top - 10 - fh, TL);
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
        int bob = hr.alive() ? (((tick / 450) + i + 1) & 1) : 0;
        Image im = Sprites.personFight(hr.kind, 32, 48, !hr.alive());
        if (im != null) g.drawImage(im, cx - 16, base - 48 - bob, TL);
        else drawFighter(g, cx, base, HBODY[hr.kind], HHAIR[hr.kind], hr.alive());
        int bw = 60;
        int infoTop = base - HERO_H - (fh + 20) - 4;
        // tên + cấp
        g.setColor(hr.alive() ? 0xFFFFFF : 0x888888);
        String lvs = " Lv" + hr.lv;
        String t = fit(hr.name, w * 32 / 100);
        g.drawString(lvs.trim(), cx - font.stringWidth(lvs.trim()) / 2, infoTop - fh, TL);
        g.drawString(t, cx - font.stringWidth(t) / 2, infoTop, TL);
        // HP và MP: thanh mảnh, số nhỏ ghi trên thanh
        int y1 = infoTop + fh + 1;
        drawBar(g, cx - bw / 2, y1, bw, 7, hr.hp, hr.maxHp, 0x33BB33);
        String hs = hr.hp + "/" + hr.maxHp;
        tiny(g, hs, cx - tinyW(hs) / 2, y1 + 1, 0xFFFFFF);
        drawBar(g, cx - bw / 2, y1 + 8, bw, 7, hr.mp, hr.maxMp, 0x3377DD);
        String ms = hr.mp + "/" + hr.maxMp;
        tiny(g, ms, cx - tinyW(ms) / 2, y1 + 9, 0xFFFFFF);
        // thanh tiến độ EXP màu trắng
        g.setColor(0x333333);
        g.fillRect(cx - bw / 2, y1 + 16, bw + 1, 3);
        g.setColor(0xFFFFFF);
        g.fillRect(cx - bw / 2, y1 + 16, Math.max(0, bw * hr.exp / hr.expNext), 3);
        boolean turn = (bPhase == B_MENU || bPhase == B_SKILL || bPhase == B_TARGET) && bActor == i;
        if (turn) drawArrow(g, cx, infoTop - 10, 0xFFDD33);
        if (bPhase == B_TARGET && bTMode == 2 && bTarget == i) drawArrow(g, cx, infoTop - 10, 0x44DD66);
    }

    private void drawMark(Graphics g, int cx, int y, boolean done) {
        g.setColor(0x000000);
        g.fillArc(cx - 12, y - 2, 24, 24, 0, 360);
        g.fillTriangle(cx - 6, y + 18, cx + 6, y + 18, cx, y + 26);
        g.setColor(done ? 0x33DD55 : 0xFFD21F);
        g.fillArc(cx - 10, y, 20, 20, 0, 360);
        g.setColor(0x000000);
        if (done) {
            g.fillRect(cx - 5, y + 4, 10, 3);
            g.fillRect(cx + 2, y + 6, 3, 5);
            g.fillRect(cx - 2, y + 9, 5, 3);
            g.fillRect(cx - 2, y + 11, 3, 2);
        } else g.fillRect(cx - 2, y + 3, 4, 10);
        g.fillRect(cx - 2, y + 15, 4, 3);
    }

    private void drawGate(Graphics g, int x, int y, int dest) {
        int[] col = {0xC0392B, 0x2E86C1, 0x27AE60, 0x8E44AD, 0xD68910, 0x16A085};
        int c = col[dest % col.length];
        g.setColor(0x1A1022);
        g.fillRect(x + 7, y + 12, 22, 28);
        g.setColor(((tick / 250) & 1) == 0 ? 0xFFE680 : 0xFFC940);
        g.fillArc(x + 9, y + 16, 18, 18, 0, 360);
        g.fillRect(x + 9, y + 25, 18, 15);
        for (int i = 0; i < 2; i++) {
            int cx = x + i * 28;
            g.setColor(shadeColor(c, -40));
            g.fillRect(cx, y + 8, 8, 32);
            g.setColor(c);
            g.fillRect(cx + 1, y + 9, 5, 30);
            g.setColor(0xDDDDDD);
            g.fillRect(cx - 1, y + 37, 10, 4);
        }
        g.setColor(shadeColor(c, -50));
        g.fillRect(x - 3, y + 4, 42, 9);
        g.setColor(c);
        g.fillRect(x - 2, y + 5, 40, 6);
        g.fillTriangle(x + 2, y + 5, x + 18, y - 7, x + 34, y + 5);
        g.setColor(0xFFDD33);
        g.fillArc(x + 14, y - 3, 8, 8, 0, 360);
        g.drawLine(x - 2, y + 11, x + 37, y + 11);
    }

    private void drawBackdrop(Graphics g, int sh, int ground) {
        boolean cave = st >= 5 && st <= 10;
        int id = map != null ? map.id : 0;
        int land = cave ? 0x2A2030 : (map != null ? shadeColor(map.base == WorldMap.FLOOR ? map.cFloor : map.cGrass, -30) : 0x2F5A2F);
        int sky = love ? 0x4A2A5A : (cave ? 0x120C1C : 0x14234A);
        for (int i = 0; i < 8; i++) { // trời chuyển màu
            g.setColor(shadeColor(sky, i * 9));
            g.fillRect(0, ground * i / 8, w, ground / 8 + 1);
        }
        if (!cave) {
            g.setColor(0xEEEECC);
            g.fillArc(w * 48 / 100, 8, 18, 18, 0, 360);
            g.setColor(0xCCCCAA);
            g.fillArc(w * 48 / 100 + 4, 12, 5, 5, 0, 360);
            g.setColor(0xFFFFFF);
            for (int i = 0; i < 18; i++) g.fillRect((i * 71 + 23) % w, (i * 37 + 11) % Math.max(1, ground - 30), 1 + i % 5 / 4, 1);
            g.setColor(shadeColor(sky, 40));
            for (int i = 0; i < 3; i++) g.fillArc(i * w / 3 + 10, 26 + i * 9, 50, 11, 0, 360);
        }
        for (int layer = 0; layer < 2; layer++) { // hai lớp núi
            g.setColor(shadeColor(land, (cave ? 8 : -35) + layer * 18));
            for (int i = -1; i < 5; i++) {
                int mx = i * w / 4 + layer * 30, top = ground - 44 + layer * 18 - (i & 1) * 12;
                g.fillTriangle(mx - 20, ground, mx + w / 8, top, mx + w / 4 + 20, ground);
            }
        }
        if (cave) { // thạch nhũ
            g.setColor(0x3A2C48);
            for (int i = 0; i < 12; i++) g.fillTriangle(i * w / 11 - 8, 0, i * w / 11, 14 + i * 13 % 22, i * w / 11 + 8, 0);
        } else Decor.skyline(g, id, w, ground);
        g.setColor(land);
        g.fillRect(0, ground, w, sh - ground);
        for (int y = ground, step = 5; y < sh; y += step, step += 3) { // vân đất theo phối cảnh
            g.setColor(shadeColor(land, -16));
            g.drawLine(0, y, w, y);
            g.setColor(shadeColor(land, 18));
            for (int x = (y * 7) % 37; x < w; x += 37) g.fillRect(x, y + 2, 4 + step / 5, 2);
        }
        g.setColor(shadeColor(land, -35));
        for (int x = 4; x < w; x += 23) {
            g.drawLine(x, sh - 1, x - 3, sh - 8);
            g.drawLine(x, sh - 1, x + 1, sh - 11);
            g.drawLine(x, sh - 1, x + 5, sh - 7);
        }
    }

    private void drawBattle(Graphics g) {
        int fh = font.getHeight();
        int ph = panelH();
        int sh = h - ph;
        int ground = sh * 55 / 100;
        jolt = Fx.shake > 0 ? ((tick / 40 & 1) == 0 ? 3 : -3) : 0;
        g.translate(jolt, 0);
        drawBackdrop(g, sh, ground);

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
            int bw2 = Math.min(w - 20, 220), bh2 = lines * (fh + 2) + 14;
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
                    g.drawString(fit(ln, bw2 - 8), w / 2, y, Graphics.TOP | Graphics.HCENTER);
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

    /** Bảng lựa chọn: 2 dòng ở dưới cùng màn hình. */
    private void drawBattlePanel(Graphics g, int sh, int fh) {
        Fx.draw(g);
        g.translate(-jolt, 0);
        jolt = 0;
        int ph = h - sh;
        g.setColor(0x0A0A18);
        g.fillRect(0, sh, w, ph);
        g.setColor(0x8888CC);
        g.drawLine(0, sh, w, sh);
        int cw = (w - 16) / 2;
        int r1 = sh + 5, r2 = sh + 5 + fh + 4;
        Hero a = bt[clamp(bActor, 0, bt.length - 1)];
        if (bPhase == B_SKILL) {
            int n = a.skillCount();
            if (skSeen != bSkSel) {
                skSeen = bSkSel;
                skSince = tick;
            }
            if ((tick - skSince + 1000000) % 1000000 >= 2000) {
                int[] d = skd(a, bSkSel);
                String[] what = {"", "Đánh mạnh 1 quái", "Đánh tất cả quái", "Đánh và gây chảy máu",
                    "Hồi máu 1 đồng đội", "Hồi máu cả đội", "Tạo khiên bảo vệ", "Đánh, làm choáng 1 quái",
                    "Đánh, làm choáng cả bầy"};
                g.setColor(0x14102A);
                g.fillRect(2, sh - fh * 2 - 10, w - 4, fh * 2 + 8);
                g.setColor(0xFFDD33);
                g.drawRect(2, sh - fh * 2 - 10, w - 5, fh * 2 + 7);
                g.drawString(fit(Hero.SKN[a.kind][bSkSel] + ": " + what[d[2]], w - 14), 8, sh - fh * 2 - 6, TL);
                g.setColor(0xFFFFFF);
                g.drawString("Tốn " + skillCost(a, bSkSel) + " MP, hồi chiêu " + d[1] + " lượt", 8, sh - fh - 5, TL);
            }
            for (int i = 0; i < n; i++) {
                int x = 12 + (i % 2) * cw;
                int y = i < 2 ? r1 : r2;
                boolean ok = !bBlock[i] && a.mp >= skillCost(a, i);
                g.setColor(i == bSkSel ? 0xFFDD33 : (ok ? 0xFFFFFF : 0x777777));
                if (i == bSkSel) g.drawString(">", x - 8, y, TL);
                String lab = Hero.SKN[a.kind][i] + (bBlock[i] ? " (chờ)" : " " + skillCost(a, i) + "MP");
                g.drawString(fit(lab, cw - 8), x, y, TL);
            }
            return;
        }
        if (bPhase == B_TARGET) {
            g.setColor(0xFFFFFF);
            g.drawString(bTMode == 1 ? "Chọn quái: bấm trái/phải rồi OK" : "Chọn người: bấm trái/phải rồi OK", 8, r1, TL);
            g.setColor(0xAAAAAA);
            g.drawString("Back: hủy", 8, r2, TL);
            return;
        }
        boolean live = (bPhase == B_MENU);
        String[] items = {"Đánh", "Kỹ năng", "Thuốc", "Chạy"};
        boolean[] ok = {true, true, canPotion(), foes[0].boss == 0 || st == 4};
        if (bPotAsk) {
            items = new String[] {"Thuốc HP x" + potions, "Thuốc MP x" + mpots, "Quay lại", ""};
            ok = new boolean[] {potions > 0, mpots > 0, true, true};
        }
        for (int i = 0; i < 4; i++) {
            int x = 12 + (i % 2) * cw;
            int y = i < 2 ? r1 : r2;
            int col = !live ? 0x666666 : (!ok[i] ? 0x777777 : (i == bSel ? 0xFFDD33 : 0xFFFFFF));
            g.setColor(col);
            if (live && i == bSel) g.drawString(">", x - 8, y, TL);
            g.drawString(items[i], x, y, TL);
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
        drawCenter(g, "Không nhận được thưởng.", h / 2);
        drawCenter(g, "Nhấn OK để tỉnh lại", h / 2 + fh + 4);
    }

    private void drawBoss(Graphics g) {
        // màu: 0 da, 1 tối, 2 đen, 3 đỏ, 4 vàng, 5 răng, 6 sừng
        int[][] face = {
            {1,6, 14,0,22,42,40,26}, {1,6, 82,0,74,42,56,26}, {0,0, 48,50,32,34}, {1,0, 20,58,76,58,48,95},
            {1,0, 2,40,24,44,22,62}, {1,0, 94,40,72,44,74,62}, {1,1, 20,32,44,48,22,42}, {1,1, 76,32,52,48,74,42},
            {1,4, 24,44,43,51,28,52}, {1,4, 72,44,53,51,68,52}, {1,3, 33,46,36,52,30,49}, {1,3, 63,46,60,52,66,49},
            {1,1, 44,60,52,60,48,50}, {1,2, 18,62,78,62,48,88}, {1,3, 30,72,66,72,48,85},
            {1,5, 22,63,29,64,27,73}, {1,5, 32,64,39,65,36,72}, {1,5, 43,65,53,65,48,73}, {1,5, 57,65,64,64,60,72},
            {1,5, 67,64,74,63,69,73}, {1,5, 37,82,43,84,41,75}, {1,5, 59,82,53,84,55,75}
        };
        int el = (tick - endAt + 1000000) % 1000000, size = h - 16;
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        if (el < 800) return;
        if (boss == null) {
            int[] pal = {0x6A2A4A, 0x2A0A20, 0x0A0008, 0xD01818, 0xFFE020, 0xF0E8D0, 0x8A7A60};
            boss = Image.createRGBImage(MonsterArt.raster(face, pal, size, size, 96, 96), size, size, true);
        }
        int x = (w - size) / 2, y = 8 + (el > 5000 ? (el / 90 & 1) * 2 : 0);
        g.drawImage(boss, x, y, TL);
        g.setColor(0x000000);
        int dark = 8 - (el - 800) / 400; // hiện dần qua các vạch tối
        for (int i = 0; dark > 0 && i < h; i += 8) g.fillRect(0, i, w, dark);
        if (el > 4200) {
            g.setColor(0xCC2222);
            drawCenter(g, "Khà khà khà...", h - font.getHeight() - 2);
        }
    }

    private void drawEnd(Graphics g) {
        if (endStep == 1) {
            drawBoss(g);
            return;
        }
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
            drawCenter(g, "Nhấn OK để tiếp tục", h - fh * 2);
        }
    }
}
