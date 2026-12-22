import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.GameCanvas;
import javax.microedition.rms.RecordStore;

public class Game extends GameCanvas implements Runnable {
    private static final int TITLE = 0, MAP = 1, BATTLE = 2, LIST = 3, OVER = 4, CUT = 5, END = 6, MINI = 7;
    private static final int K_UP = 1, K_DOWN = 2, K_LEFT = 4, K_RIGHT = 8, K_OK = 16, K_MENU = 32, K_BACK = 64;
    private static final int TS = 16;

    // Loại danh sách
    private static final int L_TITLE = 0, L_MAIN = 1, L_STATUS = 2, L_BAG = 3, L_BAGHERO = 4, L_SHOP = 5, L_SMITH = 6,
            L_TRAVEL = 7, L_SET = 8, L_NPC = 9, L_JOURNAL = 10, L_CHEAT = 11, L_ARCADE = 12, L_MODE_HERO = 13;

    // Pha trận đánh
    private static final int B_MENU = 0, B_MSG = 1, B_SKILL = 2, B_TARGET = 3, B_ANIM = 4;
    private static final int A_MENU = 0, A_NEXT = 1, A_ENEMY = 2, A_ROUND = 3, A_EXIT = 4, A_LOSE = 5,
            A_WIN = 6, A_START = 7, A_LOSEDO = 8;
    private static final int TL = Graphics.TOP | Graphics.LEFT;
    private static final int RIG_ROUNDS = 6;
    private static final int HERO_H = 38;
    private static final int ME = 6;
    private static final int TRAVEL_COST = 30;

    // Chuỗi phím Cheat: Lên, Lên, Xuống, Xuống, Trái, Phải, Trái, Phải, Giữa (OK)
    private static final int[] CHEAT_SEQ = {K_UP, K_UP, K_DOWN, K_DOWN, K_LEFT, K_RIGHT, K_LEFT, K_RIGHT, K_OK};

    // Câu thoại riêng cho từng loại NPC (0..10)
    private static final String[] NPC_UNIQUE_TALK = {
        "Hoa: Tớ sẽ luôn ở bên cạnh cậu, Tuấn ơi!",
        "GVCN: Em nhớ ôn luyện kỹ và giữ sức khỏe trước khi vào hang nhé.",
        "Hiệu trưởng: Cả trường đều đặt trọn niềm tin vào em.",
        "Bạn học: Có chuyện gì cứ rủ tớ đi luyện cùng nhé!",
        "Cảnh sát: Khu vực này đang được tuần tra, em cứ yên tâm.",
        "Y tá: Cần thuốc hồi sức thì ghé trạm y tế lấy nhé.",
        "Dân làng: Cảm ơn cậu đã bảo vệ mọi người suốt thời gian qua.",
        "Trưởng thôn: Hãy hoàn thành nhiệm vụ theo thứ tự để ta trao thưởng và giao việc mới.",
        "Thợ rèn: Có đủ mảnh ghép thì đem tới đây ta rèn cho món cực phẩm!",
        "Y tá: Thương binh đang được chăm sóc, cố gắng lên nhé!",
        "Dân làng: Làng ta yên bình nhờ có cậu..."
    };

    private static final int[] BODY = {0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA, 0x884444, 0x333333, 0xAA7722, 0x777777, 0xFFFFFF, 0x66AA66};
    private static final int[] HAIR = {0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111, 0x442200, 0xAA2222, 0xDDDDDD, 0x222222, 0x442200, 0x553311};
    private static final int[] NPCP = {1, 2, 3, 4, 5, 0, 6, 7, 8, 9, 10};
    private static final int[] HBODY = {0x2255CC, 0xFF66AA, 0x22AA66, 0x884488, 0xEE9933, 0x2244AA};
    private static final int[] HHAIR = {0x442200, 0x221100, 0x666666, 0xCCCCCC, 0x663300, 0x111111};
    private static final int[] GCOL = {0xCCCC33, 0x4466FF, 0xEEEEEE, 0xEE8844, 0x3399FF, 0x22AA44, 0xCC9944, 0x888888,
            0xAA55CC, 0x44CC88, 0x6699CC, 0xDDAA44, 0x55AAEE, 0xCCEEFF, 0xCC2244};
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
    private boolean love, lastLost, hasSave;
    private int gold, potions, mpots, st, towerFloor, arenaWins;
    private int[] heroTowerFloor = new int[6]; // Lưu tầng tháp riêng từng nhân vật
    private int[] gear = new int[Items.N];
    private int[] frag = new int[Items.N];
    private int[] qs = new int[Quests.N], qp = new int[Quests.N];
    private int[] mapKills = new int[WorldMap.N];
    private int targetLairLv = 0;
    private boolean allOutWar = false;
    private boolean lairReset = false;
    private int coopPartner = -1, coopLeft, coopQuest = -1;
    private boolean coopX2;
    private int speed = 1;
    private boolean autosave = true;
    private int px, py, pdir;
    private WorldMap[] maps = new WorldMap[WorldMap.N];
    private WorldMap map;
    private int moveCd, walkT, stepN;
    private String toastMsg = "";
    private int toastTime;

    // ---- cheat & mode chọn nhân vật ----
    private int cheatIdx = 0;
    private int pendingMode = 0; // 1 Tháp, 2 Đấu trường, 3 Khu vui chơi
    private int modeHero = 0;
    private int miniType = 0; // 0 Xếp gạch, 1 Lật thẻ, 2 Phím theo lượt, 3 Bấm đúng nhịp
    private int miniQuestId = -1;

    // ---- dữ liệu mini-game ----
    private int mgStreak, mgBest, mgTimer, mgScore;
    private int mgTargetPos, mgCursor, mgDir;
    private int[] mgSeq = new int[8];
    private int mgSeqLen, mgSeqPos;
    private int[] mgCards = new int[8];
    private boolean[] mgOpen = new boolean[8];
    private boolean[] mgMatch = new boolean[8];
    private int mgSelCard = 0, mgFirstCard = -1, mgHideT = 0;
    private int mgBrickX = 2, mgBrickY = 0, mgBrickColH = 0;
    private int[] mgCols = new int[5];

    // ---- quái chạy trên bản đồ ----
    private int[] ex = new int[ME], ey = new int[ME], en = new int[ME], ecd = new int[ME], eidx = new int[ME];
    private boolean[] eon = new boolean[ME];
    private int contactCd, battleEntity = -1, bKind;

    // ---- danh sách / menu ----
    private int lType, lArg, lSel, lTop, lN;
    private int[] stT = new int[8], stA = new int[8];
    private int stN;
    private String[] lItems = new String[64];
    private boolean[] lOn = new boolean[64];
    private int[] lId = new int[64];
    private String lTitle = "";
    private boolean lFromTitle;

    // ---- hội thoại ----
    private String[] script;
    private int sp, cutReturn, cutBg, flashT;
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
    private boolean bSupportUsed;
    private int[][] heroCd = new int[6][4];
    private boolean[] heroStun = new boolean[6];
    private String bMsg = "", banner = "";
    private int bannerT;

    // ---- số nảy ----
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

    protected void sizeChanged(int ww, int hh) { w = ww; h = hh; }

    public void start() {
        if (running) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void stop() { running = false; }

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
                try { Thread.sleep(40 - spent); } catch (InterruptedException e) {}
            }
        }
    }

    protected synchronized void keyPressed(int kc) {
        int b = bit(kc);
        held |= b;
        pressed |= b;
    }

    protected synchronized void keyReleased(int kc) { held &= ~bit(kc); }
    protected void hideNotify() { held = 0; }

    private synchronized int takePressed() {
        int v = pressed;
        pressed = 0;
        return v;
    }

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
        try { ga = getGameAction(kc); } catch (IllegalArgumentException e) { return 0; }
        switch (ga) {
            case UP: return K_UP;
            case DOWN: return K_DOWN;
            case LEFT: return K_LEFT;
            case RIGHT: return K_RIGHT;
            case FIRE: return K_OK;
        }
        return 0;
    }

    private void checkCheat(int pr) {
        if (pr == 0 || state == MINI) return;
        int want = CHEAT_SEQ[cheatIdx];
        if ((pr & want) != 0) {
            cheatIdx++;
            if (cheatIdx >= CHEAT_SEQ.length) {
                cheatIdx = 0;
                if (roster[0] != null) {
                    toast("ĐÃ MỞ MENU CHEAT!");
                    openChild(L_CHEAT, 0);
                }
            }
        } else {
            cheatIdx = ((pr & CHEAT_SEQ[0]) != 0) ? 1 : 0;
        }
    }

    private WorldMap getMap(int id) {
        if (maps[id] == null) maps[id] = WorldMap.create(id);
        return maps[id];
    }

    private void toast(String s) { toastMsg = s; toastTime = 3000; }

    private void warp(int id, int x, int y) {
        map = getMap(id);
        px = x; py = y;
        moveCd = 200;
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

    private static int toInt(String s) { return Integer.parseInt(s); }
    private static int clamp(int v, int lo, int hi) { return v < lo ? lo : (v > hi ? hi : v); }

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

    private boolean hubOpen() { return st >= 2 && st != 3 && st < 11; }
    private int dmgCalc(int atk, int def) { return Math.max(1, atk * 100 / (100 + def) + U.rnd(Math.max(2, atk / 12))); }

    // ================================================================ cập nhật

    private void update(int dt) {
        tick = (tick + dt) % 1000000;
        if (toastTime > 0) toastTime -= dt;
        for (int i = 0; i < MAXF; i++) if (fS[i] != null) fAge[i] += dt;
        int pr = takePressed();
        checkCheat(pr);
        switch (state) {
            case TITLE: case LIST: updateList(pr); break;
            case MAP: updateMap(dt, pr); break;
            case BATTLE: updateBattle(dt, pr); break;
            case MINI: updateMini(dt, pr); break;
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
                    openRoot(L_TITLE, 0);
                }
                break;
        }
    }

    private void newGame() {
        for (int i = 0; i < roster.length; i++) {
            roster[i] = Hero.make(i);
            heroTowerFloor[i] = 0;
        }
        tuan = roster[0];
        love = false; lastLost = false;
        gold = 20; potions = 3; mpots = 1; st = 0; towerFloor = 0; arenaWins = 0;
        targetLairLv = 0; allOutWar = false; lairReset = false;
        coopPartner = -1; coopLeft = 0; coopQuest = -1; coopX2 = false;
        for (int i = 0; i < Items.N; i++) { gear[i] = 0; frag[i] = 0; }
        for (int i = 0; i < Quests.N; i++) { qs[i] = 0; qp[i] = 0; }
        for (int i = 0; i < WorldMap.N; i++) mapKills[i] = 0;
        nextTeam = null; pdir = 3; lFromTitle = false;
        warp(0, 7, 6);
        state = MAP;
        runScript(Story.S_PROLOGUE, MAP);
    }

    // ================================================================ bản đồ

    private void updateMap(int dt, int pr) {
        if (contactCd > 0) contactCd -= dt;
        if (walkT > 0) walkT -= dt;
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
                talkNpc(Story.NPC[n][6], Story.NPC[n][3]);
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
                moveCd = 130;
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

    private void talkNpc(int code, int npcKind) {
        if (code >= 0) {
            runScript(code, MAP);
        } else if (code == -200) {
            if (st == 2 && qs[16] == 1) runScript(Story.S_ASSAULT, MAP);
            else if (st == 2) runScript(Story.S_HT_IDLE, MAP);
            else runScript(Story.S_T_HT, MAP);
        } else if (code <= -100) {
            lFromTitle = false;
            openRoot(L_NPC, -100 - code);
        } else {
            toast(NPC_UNIQUE_TALK[clamp(npcKind, 0, NPC_UNIQUE_TALK.length - 1)]);
        }
    }

    private String blockReason(int mapId) {
        if (mapId == WorldMap.VILLAGE && st < 2) return "Chưa thể rời trường lúc này.";
        if (mapId == 5) {
            if (st < 4) return "Chưa đến lúc vào hang.";
            if (qs[15] == 0 && st == 4 && tuan.lv < (targetLairLv > 0 ? targetLairLv : Story.LAIR_LV)) {
                return "Cần hoàn thành nhiệm vụ Trưởng thôn trước khi vào hang!";
            }
        }
        return null;
    }

    private void tryMove(int dx, int dy) {
        int nx = px + dx, ny = py + dy;
        if (map.blocked(nx, ny) || npcAt(nx, ny) >= 0) return;
        px = nx; py = ny;
        walkT = 220; stepN++;
        int tile = map.t[ny][nx];
        if (tile == WorldMap.PORTAL) {
            int[] pt = map.portalAt(nx, ny);
            if (pt != null) {
                String why = blockReason(pt[2]);
                if (why != null) {
                    toast(why);
                    px -= dx; py -= dy;
                    return;
                }
                if (pt[2] == 5 && (st == 4 || lairReset)) {
                    lairReset = false;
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
        else if (tile == WorldMap.TOWER) toast("Tháp thử thách: nhấn OK để chọn nhân vật");
        else if (tile == WorldMap.ARENA) toast("Đấu trường: nhấn OK để chọn nhân vật");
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
        } else if (tile == WorldMap.SHOP) {
            lFromTitle = false; openRoot(L_SHOP, 0);
        } else if (tile == WorldMap.TOWER) {
            pendingMode = 1; lFromTitle = false; openRoot(L_MODE_HERO, 0);
        } else if (tile == WorldMap.ARENA) {
            pendingMode = 2; lFromTitle = false; openRoot(L_MODE_HERO, 0);
        }
    }

    // ================================================================ quái chạy trên bản đồ

    private boolean roaming() { return st >= 2 && st != 3 && map.id != 0 && map.id != WorldMap.VILLAGE; }

    private void spawnEntities() {
        for (int i = 0; i < ME; i++) { eon[i] = false; ecd[i] = 0; }
        if (!roaming()) return;
        int n = Math.min(ME, 4 + map.w * map.h / 450);
        for (int i = 0; i < n; i++) placeEntity(i);
    }

    private void placeEntity(int i) {
        for (int k = 0; k < 60; k++) {
            int x = 1 + U.rnd(map.w - 2), y = 1 + U.rnd(map.h - 2);
            if (!map.walkable(x, y) || Math.abs(x - px) + Math.abs(y - py) < 7 || npcAt(x, y) >= 0) continue;
            ex[i] = x; ey[i] = y;
            en[i] = 1 + U.rnd(3);
            eidx[i] = U.rnd(3);
            ecd[i] = 200 + U.rnd(600);
            eon[i] = true;
            return;
        }
        ecd[i] = 3000;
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
            ex[i] = nx; ey[i] = ny;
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
        bKind = 0; rType = 2;
        Monster[] fs = Monster.encounter(map.id, 1 + U.rnd(3), tuan.lv);
        coopX2 = false;
        if (coopLeft > 0 && coopPartner >= 0) {
            nextTeam = new int[] {0, coopPartner};
            coopX2 = true;
        }
        startBattle(fs, -1, 0);
    }

    private void startTowerForHero(int hi) {
        modeHero = hi;
        int f = heroTowerFloor[hi] + 1;
        bKind = 1; battleEntity = -1; rType = 1;
        nextTeam = new int[] {hi};
        startBattle(Monster.towerWave(f), -1, 1);
    }

    private void startArenaForHero(int hi) {
        modeHero = hi;
        bKind = 2; battleEntity = -1; rType = 3;
        nextTeam = new int[] {hi};
        startBattle(Monster.arenaForHero(roster[hi].lv, arenaWins), -1, 1);
    }

    // ================================================================ mini-game (Khu vui chơi + Nhiệm vụ)

    private void startMiniGame(int type, int hi, int questId) {
        miniType = type;
        modeHero = hi;
        miniQuestId = questId;
        mgStreak = 0; mgBest = 0; mgScore = 0; mgTimer = 0;
        if (type == 0) { // Xếp gạch
            for (int i = 0; i < 5; i++) mgCols[i] = 0;
            mgBrickX = 2; mgBrickY = 0; mgBrickColH = 0;
        } else if (type == 1) { // Lật thẻ bài
            int[] pair = {0, 0, 1, 1, 2, 2, 3, 3};
            for (int i = 7; i > 0; i--) {
                int j = U.rnd(i + 1);
                int t = pair[i]; pair[i] = pair[j]; pair[j] = t;
            }
            for (int i = 0; i < 8; i++) { mgCards[i] = pair[i]; mgOpen[i] = false; mgMatch[i] = false; }
            mgSelCard = 0; mgFirstCard = -1; mgHideT = 0;
        } else if (type == 2) { // Bấm phím theo lượt
            mgSeqLen = 4; mgSeqPos = 0;
            for (int i = 0; i < mgSeqLen; i++) mgSeq[i] = U.rnd(4);
        } else { // Bấm đúng nhịp
            mgCursor = 0; mgDir = 1; mgTargetPos = 45 + U.rnd(10);
        }
        state = MINI;
    }

    private void finishMiniGame() {
        int best = Math.max(1, mgBest);
        int expGain = best * 25;
        int goldGain = best * 8;
        Hero target = roster[clamp(modeHero, 0, roster.length - 1)];
        gold += goldGain;
        target.addExp(expGain);
        if (miniQuestId >= 0 && qs[miniQuestId] == 1) {
            qp[miniQuestId] = Quests.Q[miniQuestId][3];
            qs[miniQuestId] = 2;
        }
        toast("Chuỗi dài nhất: " + best + " (+" + expGain + " EXP, +" + goldGain + "g)");
        miniQuestId = -1;
        state = MAP;
    }

    private void updateMini(int dt, int pr) {
        if ((pr & K_BACK) != 0) { finishMiniGame(); return; }
        if (miniType == 0) { // Xếp gạch
            if ((pr & K_LEFT) != 0 && mgBrickX > 0) mgBrickX--;
            if ((pr & K_RIGHT) != 0 && mgBrickX < 4) mgBrickX++;
            mgTimer += dt;
            if (mgTimer >= 260 || (pr & (K_DOWN | K_OK)) != 0) {
                mgTimer = 0;
                mgBrickY++;
                if (mgBrickY >= 6) {
                    mgCols[mgBrickX]++;
                    mgStreak++;
                    if (mgStreak > mgBest) mgBest = mgStreak;
                    mgScore += 10;
                    boolean full = true;
                    for (int i = 0; i < 5; i++) if (mgCols[i] < 1) full = false;
                    if (full) {
                        for (int i = 0; i < 5; i++) mgCols[i]--;
                        mgScore += 50;
                    }
                    if (mgCols[mgBrickX] >= 6) { finishMiniGame(); return; }
                    mgBrickY = 0; mgBrickX = 2;
                }
            }
        } else if (miniType == 1) { // Lật thẻ
            if (mgHideT > 0) {
                mgHideT -= dt;
                if (mgHideT <= 0) {
                    for (int i = 0; i < 8; i++) if (!mgMatch[i]) mgOpen[i] = false;
                    mgFirstCard = -1;
                }
                return;
            }
            if ((pr & K_LEFT) != 0) mgSelCard = (mgSelCard + 7) % 8;
            if ((pr & K_RIGHT) != 0) mgSelCard = (mgSelCard + 1) % 8;
            if ((pr & K_UP) != 0) mgSelCard = (mgSelCard + 4) % 8;
            if ((pr & K_DOWN) != 0) mgSelCard = (mgSelCard + 4) % 8;
            if ((pr & K_OK) != 0 && !mgMatch[mgSelCard] && !mgOpen[mgSelCard]) {
                mgOpen[mgSelCard] = true;
                if (mgFirstCard < 0) {
                    mgFirstCard = mgSelCard;
                } else {
                    if (mgCards[mgFirstCard] == mgCards[mgSelCard]) {
                        mgMatch[mgFirstCard] = true; mgMatch[mgSelCard] = true;
                        mgFirstCard = -1;
                        mgStreak++; if (mgStreak > mgBest) mgBest = mgStreak;
                        boolean done = true;
                        for (int i = 0; i < 8; i++) if (!mgMatch[i]) done = false;
                        if (done) finishMiniGame();
                    } else {
                        mgStreak = 0;
                        mgHideT = 700;
                    }
                }
            }
        } else if (miniType == 2) { // Phím theo lượt
            int k = -1;
            if ((pr & K_UP) != 0) k = 0;
            else if ((pr & K_DOWN) != 0) k = 1;
            else if ((pr & K_LEFT) != 0) k = 2;
            else if ((pr & K_RIGHT) != 0) k = 3;
            if (k >= 0) {
                if (k == mgSeq[mgSeqPos]) {
                    mgSeqPos++;
                    mgStreak++; if (mgStreak > mgBest) mgBest = mgStreak;
                    if (mgSeqPos >= mgSeqLen) {
                        mgSeqLen = Math.min(8, mgSeqLen + 1);
                        mgSeqPos = 0;
                        for (int i = 0; i < mgSeqLen; i++) mgSeq[i] = U.rnd(4);
                    }
                } else {
                    finishMiniGame();
                }
            }
        } else { // Bấm đúng nhịp
            mgCursor += mgDir * (Math.max(1, dt / 12));
            if (mgCursor >= 100) { mgCursor = 100; mgDir = -1; }
            if (mgCursor <= 0) { mgCursor = 0; mgDir = 1; }
            if ((pr & K_OK) != 0) {
                if (Math.abs(mgCursor - mgTargetPos) <= 12) {
                    mgStreak++; if (mgStreak > mgBest) mgBest = mgStreak;
                    mgTargetPos = 15 + U.rnd(70);
                } else {
                    finishMiniGame();
                }
            }
        }
    }

    // ================================================================ nhiệm vụ

    private boolean qAvail(int i) {
        int[] q = Quests.Q[i];
        if (qs[i] != 0 || tuan.lv < q[4] || st < q[5] || st > q[6]) return false;
        if (i == 16 && qs[14] != 3) return false;
        if (i == 15 && qs[14] != 3) return false;
        // Tuần tự theo từng người giao: hoàn thành và nhận thưởng nhiệm vụ trước mới mở tiếp
        for (int j = 0; j < i; j++) {
            if (Quests.Q[j][0] == q[0] && qs[j] != 3 && q[1] != Quests.T_REPORT) {
                if (st >= Quests.Q[j][5] && st <= Quests.Q[j][6]) return false;
            }
        }
        return true;
    }

    private String qProgress(int i) {
        int[] q = Quests.Q[i];
        int t = q[1];
        if (t == Quests.T_LEVEL) return "Lv" + tuan.lv + "/" + q[2];
        if (t == Quests.T_TOWER) return "Tầng " + heroTowerFloor[0] + "/" + q[2];
        if (t == Quests.T_REPORT) return i == 15 ? "đến Hang Yêu Vương" : "báo cáo Hiệu trưởng";
        if (t == Quests.T_ALLMAP) {
            int done = 0, total = 14;
            for (int m = 1; m <= 16; m++) if (m != 5 && m != 6 && mapKills[m] > 0) done++;
            return "Lv" + tuan.lv + "/" + targetLairLv + " Map " + done + "/" + total;
        }
        return qp[i] + "/" + q[3];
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

    private void qAccept(int i) {
        int[] q = Quests.Q[i];
        qs[i] = 1; qp[i] = 0;
        if (q[1] == Quests.T_COOP) {
            coopPartner = q[2]; coopLeft = q[3]; coopQuest = i;
        } else if (i == 14) { // Nhiệm vụ Trưởng làng Lv hiện tại + 15 & toàn bản đồ
            targetLairLv = tuan.lv + 15;
            allOutWar = true;
            for (int m = 0; m < WorldMap.N; m++) mapKills[m] = 0;
            runScriptLines(new String[] {
                "Tuấn|Cháu đồng ý! Cháu sẽ rèn luyện lên Lv" + targetLairLv + "!",
                "@flash",
                "Loa cảnh báo|Do mọi người đang tập trung lại để tổng tấn công nên thiếu nhân lực bảo vệ, quái vật đang đồng loạt tấn công trên khắp cả nước, đề nghị mọi người rút lui vào trong hầm trú ẩn!",
                "Tuấn|(Ta sẽ quét sạch bầy lũ này để bảo vệ mọi người trước khi tấn công Yêu Vương!)"
            });
            return;
        } else if (q[1] == Quests.T_BUILD) {
            startMiniGame(q[2], 0, i);
            return;
        }
        qCheck();
        toast("Nhận NV: " + Quests.TITLE[i]);
    }

    private void runScriptLines(String[] lines) {
        script = lines; sp = 0; cutReturn = MAP; cutBg = 0; cutName = ""; cutText = ""; flashT = 0;
        state = CUT; held = 0;
        nextLine();
    }

    private void qCheck() {
        for (int i = 0; i < Quests.N; i++) {
            if (qs[i] != 1) continue;
            int[] q = Quests.Q[i];
            if (q[1] == Quests.T_LEVEL && tuan.lv >= q[2]) qs[i] = 2;
            else if (q[1] == Quests.T_TOWER && heroTowerFloor[0] >= q[2]) qs[i] = 2;
            else if (q[1] == Quests.T_ARENA && arenaWins >= q[3]) qs[i] = 2;
            else if (q[1] == Quests.T_ALLMAP) {
                int done = 0;
                for (int m = 1; m <= 16; m++) if (m != 5 && m != 6 && mapKills[m] > 0) done++;
                if (tuan.lv >= targetLairLv && done >= 14) qs[i] = 2;
            }
        }
    }

    private void qKill(int mapId) {
        if (allOutWar && mapId >= 0 && mapId < WorldMap.N) mapKills[mapId]++;
        for (int i = 0; i < Quests.N; i++) {
            if (qs[i] != 1) continue;
            int[] q = Quests.Q[i];
            if (q[1] == Quests.T_KILL || (q[1] == Quests.T_KILLMAP && q[2] == mapId)) {
                qp[i]++;
                if (qp[i] >= q[3]) qs[i] = 2;
            } else if (q[1] == Quests.T_COLLECT) {
                qp[i]++;
                if (qp[i] >= q[3]) qs[i] = 2;
            }
        }
        qCheck();
    }

    private void qTurnIn(int i) {
        int[] q = Quests.Q[i];
        qs[i] = 3;
        gold += q[7];
        if (q[9] > 0) gear[q[9]]++;
        if (q[10] > 0) frag[q[10]] += q[11];
        potions += q[12];
        if (q[8] > 0) tuan.addExp(q[8]);
        if (i == 14) {
            qs[15] = 1;
            runScriptLines(new String[] {
                "Trưởng thôn|Mọi người đã đến Hang Yêu Vương để chiến đấu rồi!",
                "Tuấn|Mong mọi người không sao, cháu sẽ đến đó ngay!",
                "|Nhiệm vụ cuối đã mở: Hãy tiến vào Hang Yêu Vương để tiêu diệt Yêu Vương."
            });
            return;
        }
        qCheck();
        toast("Hoàn thành: " + Quests.TITLE[i]);
    }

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
        lItems[lN] = s; lOn[lN] = on; lId[lN] = id; lN++;
    }

    private boolean heroAvail(int i) {
        if (i == 0) return true;
        if (i == 1) return st < 4 || st >= 11;
        return st >= 1 && st <= 10;
    }

    private void openRoot(int type, int arg) { stN = 0; openList(type, arg); }
    private void openChild(int type, int arg) {
        if (stN < stT.length) { stT[stN] = lType; stA[stN] = lArg; stN++; }
        openList(type, arg);
    }

    private void listBack() {
        if (lType == L_TITLE) return;
        if (stN > 0) { stN--; openList(stT[stN], stA[stN]); }
        else if (lFromTitle) { lFromTitle = false; openRoot(L_TITLE, 0); }
        else state = MAP;
    }

    private void openList(int type, int arg) {
        lType = type; lArg = arg; lN = 0; lSel = 0; lTop = 0; lTitle = "";
        state = (type == L_TITLE) ? TITLE : LIST;
        switch (type) {
            case L_TITLE:
                add("Chơi tiếp", hasSave, 0);
                add("Chơi mới", true, 1);
                add("Map", hasSave, 2);
                add("Cửa hàng", hasSave, 3);
                add("Cài đặt", true, 4);
                add("Thoát", true, 5);
                break;
            case L_MAIN:
                lTitle = "Menu";
                add("Tiếp tục", true, 0);
                add("Trạng thái", true, 1);
                add("Túi đồ (Bảng)", true, 2);
                add("Nhiệm vụ", true, 3);
                add("Map (đi bằng vàng)", hubOpen(), 4);
                add("Cửa hàng", hubOpen(), 5);
                add("Khu vui chơi", hubOpen(), 10);
                add("Đấu trường", hubOpen(), 11);
                add("Tháp thử thách", hubOpen(), 12);
                if (map != null && map.id == 5) add("Rút lui khỏi Hang", true, 13);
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
                lTitle = "Túi đồ | Vật phẩm & Mảnh";
                if (potions > 0) add("Thuốc HP | Tiêu hao | x" + potions, true, -1);
                if (mpots > 0) add("Thuốc MP | Tiêu hao | x" + mpots, true, -2);
                for (int i = 1; i < Items.N; i++) if (gear[i] > 0) add(Items.NAME[i] + " | Trang bị | x" + gear[i], true, i);
                for (int i = 1; i < Items.N; i++) if (frag[i] > 0) add("Mảnh " + Items.NAME[i] + " | Mảnh | " + frag[i] + "/" + Items.FRAG[i], false, 0);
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
                add("Thuốc HP (hồi 30%) 20g", true, -1);
                add("Thuốc MP (hồi 40%) 25g", true, -2);
                for (int i = 1; i < Items.N; i++) if (Items.PRICE[i] > 0) add(Items.NAME[i] + " " + Items.PRICE[i] + "g  Lv" + Items.REQ[i], true, i);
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
                    boolean locked = (m == 5 && st < 4);
                    add(WorldMap.NAME[m] + (locked ? " (khóa)" : ""), hubOpen() && !locked, m);
                }
                add("Về Làng quê", hubOpen() && map != null && map.id != WorldMap.VILLAGE, WorldMap.VILLAGE);
                break;
            case L_SET:
                lTitle = "Cài đặt";
                add("Tốc độ trận đánh: " + (speed == 0 ? "Chậm" : (speed == 1 ? "Vừa" : "Nhanh")), true, 0);
                add("Tự lưu khi nghỉ ở nhà: " + (autosave ? "Bật" : "Tắt"), true, 1);
                add("Xóa dữ liệu lưu", hasSave, 2);
                add("Quay lại", true, 3);
                break;
            case L_NPC:
                lTitle = Quests.GNAME[arg];
                // Nhiệm vụ thường trước, báo cáo Hiệu trưởng (16) xuống cuối
                for (int i = 0; i < Quests.N; i++) {
                    if (i == 16 || Quests.Q[i][0] != arg || qs[i] == 3) continue;
                    if (qs[i] == 0 && qAvail(i)) add("[!] " + Quests.TITLE[i], true, i);
                    else if (qs[i] == 1) add("[..] " + Quests.TITLE[i] + " " + qProgress(i), true, i);
                    else if (qs[i] == 2) add("[?] " + Quests.TITLE[i] + " - nhận thưởng", true, i);
                }
                if (arg == Quests.G_CHIEF && qs[16] != 3 && (qs[16] == 1 || qs[16] == 2 || qAvail(16))) {
                    add("[!] " + Quests.TITLE[16], true, 16);
                }
                if (arg == Quests.G_SMITH) add("Rèn đồ bằng mảnh ghép", true, -1);
                add("Nói chuyện", true, -2);
                add("Quay lại", true, -3);
                break;
            case L_JOURNAL:
                lTitle = "Nhiệm vụ";
                for (int i = 0; i < Quests.N; i++) {
                    if (qs[i] == 1) add(Quests.TITLE[i] + " " + qProgress(i), true, i);
                    else if (qs[i] == 2) add("[xong] " + Quests.TITLE[i], true, i);
                }
                if (lN == 0) add("(chưa có nhiệm vụ)", false, -1);
                break;
            case L_CHEAT:
                lTitle = "MENU CHEAT (TEST)";
                add("Tuấn +5 Level", true, 0);
                add("+2000 Vàng", true, 1);
                add("+10 Thuốc HP & MP", true, 2);
                add("+5 Mảnh mọi trang bị rèn", true, 3);
                add("Nhận toàn bộ trang bị", true, 4);
                add("Hồi đầy HP/MP cả đội", true, 5);
                break;
            case L_MODE_HERO:
                lTitle = pendingMode == 1 ? "Tháp: Chọn nhân vật" : (pendingMode == 2 ? "Đấu trường: Chọn nhân vật" : "Khu vui chơi: Chọn nhân vật");
                for (int i = 0; i < roster.length; i++) {
                    if (heroAvail(i)) {
                        String ex = pendingMode == 1 ? " (Tầng " + (heroTowerFloor[i] + 1) + ")" : "";
                        add(roster[i].name + " Lv" + roster[i].lv + ex, true, i);
                    }
                }
                break;
            case L_ARCADE:
                lTitle = "Khu vui chơi (" + roster[modeHero].name + ")";
                add("1. Xếp gạch", true, 0);
                add("2. Lật thẻ bài", true, 1);
                add("3. Phím theo lượt", true, 2);
                add("4. Bấm đúng nhịp", true, 3);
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
        if ((pr & K_BACK) != 0 || ((pr & K_MENU) != 0 && lType != L_TITLE)) { listBack(); return; }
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
        return Math.max(3, (h - (big.getHeight() + 12) - (4 * fh + 10) - fh - 8) / (fh + 3));
    }

    private void listOk() {
        int id = lId[lSel];
        switch (lType) {
            case L_TITLE:
                if (id == 0) loadGame();
                else if (id == 1) newGame();
                else if (id == 2 || id == 3) {
                    loadGame();
                    if (state == MAP) { lFromTitle = true; openRoot(id == 2 ? L_TRAVEL : L_SHOP, 0); }
                } else if (id == 4) { lFromTitle = true; openRoot(L_SET, 0); }
                else { running = false; midlet.quit(); }
                break;
            case L_MAIN:
                if (id == 0) state = MAP;
                else if (id == 1) openChild(L_STATUS, 0);
                else if (id == 2) openChild(L_BAG, 0);
                else if (id == 3) openChild(L_JOURNAL, 0);
                else if (id == 4) openChild(L_TRAVEL, 0);
                else if (id == 5) openChild(L_SHOP, 0);
                else if (id == 10) { pendingMode = 3; openChild(L_MODE_HERO, 0); }
                else if (id == 11) { pendingMode = 2; openChild(L_MODE_HERO, 0); }
                else if (id == 12) { pendingMode = 1; openChild(L_MODE_HERO, 0); }
                else if (id == 13) { lairReset = true; warp(WorldMap.VILLAGE, 28, 12); state = MAP; toast("Đã rút lui. Khi vào lại sẽ đánh lại từ đầu các ải!"); }
                else if (id == 6) saveGame();
                else if (id == 7) openChild(L_SET, 0);
                else if (id == 8) { hasSave = checkSave(); lFromTitle = false; openRoot(L_TITLE, 0); }
                else { running = false; midlet.quit(); }
                break;
            case L_BAG: openChild(L_BAGHERO, id); break;
            case L_BAGHERO: useBagItem(lArg, id); break;
            case L_SHOP: buy(id); break;
            case L_SMITH: craft(id); break;
            case L_TRAVEL: travel(id); break;
            case L_SET:
                if (id == 0) speed = (speed + 1) % 3;
                else if (id == 1) autosave = !autosave;
                else if (id == 2) deleteSave();
                else { listBack(); break; }
                saveSettings(); refresh();
                break;
            case L_NPC: npcChoose(id); break;
            case L_CHEAT:
                if (id == 0) { tuan.setLevel(tuan.lv + 5); toast("Tuấn lên Lv" + tuan.lv); }
                else if (id == 1) { gold += 2000; toast("+2000 Vàng"); }
                else if (id == 2) { potions += 10; mpots += 10; toast("+10 Thuốc HP/MP"); }
                else if (id == 3) { for (int i = 0; i < Items.CRAFT.length; i++) frag[Items.CRAFT[i]] += 5; toast("+5 Mảnh mọi loại"); }
                else if (id == 4) { for (int i = 1; i < Items.N; i++) gear[i]++; toast("Đã nhận đủ trang bị"); }
                else { healParty(100); toast("Đã hồi đầy HP/MP"); }
                refresh();
                break;
            case L_MODE_HERO:
                modeHero = id;
                if (pendingMode == 1) startTowerForHero(id);
                else if (pendingMode == 2) startArenaForHero(id);
                else openChild(L_ARCADE, 0);
                break;
            case L_ARCADE:
                startMiniGame(id, modeHero, -1);
                break;
        }
    }

    private void npcChoose(int id) {
        if (id == -3) state = MAP;
        else if (id == -2) {
            state = MAP;
            int g = lArg;
            int kind = g == Quests.G_HOA ? 0 : (g == Quests.G_GVCN ? 1 : (g == Quests.G_HT ? 2 : (g == Quests.G_BAN ? 3 :
                    (g == Quests.G_CS ? 4 : (g == Quests.G_NURSE ? 9 : (g == Quests.G_CHIEF ? 7 : (g == Quests.G_SMITH ? 8 : 10)))))));
            toast(NPC_UNIQUE_TALK[kind]);
        } else if (id == -1) openChild(L_SMITH, 0);
        else if (qs[id] == 0) { qAccept(id); refresh(); }
        else if (qs[id] == 2) { qTurnIn(id); refresh(); }
        else toast(Quests.REASON[id] + " (" + qProgress(id) + ")");
    }

    private void useBagItem(int item, int hi) {
        Hero t = roster[hi];
        if (item == -1) {
            if (t.hp >= t.maxHp) toast(t.name + " đầy máu rồi");
            else { potions--; t.hp = Math.min(t.maxHp, t.hp + Math.max(60, t.maxHp * 30 / 100)); toast(t.name + " hồi máu"); }
        } else if (item == -2) {
            if (t.mp >= t.maxMp) toast(t.name + " đầy MP rồi");
            else { mpots--; t.mp = Math.min(t.maxMp, t.mp + Math.max(20, t.maxMp * 40 / 100)); toast(t.name + " hồi MP"); }
        } else {
            if (t.lv < Items.REQ[item]) { toast("Cần Lv" + Items.REQ[item] + " để mặc " + Items.NAME[item]); return; }
            gear[item]--;
            int old = t.equip(item);
            if (old > 0) gear[old]++;
            toast(t.name + " mang " + Items.NAME[item]);
        }
        listBack(); refresh();
    }

    private void buy(int id) {
        int price = id == -1 ? 20 : (id == -2 ? 25 : Items.PRICE[id]);
        if (gold < price) { toast("Không đủ vàng!"); return; }
        gold -= price;
        if (id == -1) potions++; else if (id == -2) mpots++; else gear[id]++;
        toast("Đã mua " + (id == -1 ? "Thuốc HP" : (id == -2 ? "Thuốc MP" : Items.NAME[id])));
        refresh();
    }

    private void craft(int id) {
        if (frag[id] < Items.FRAG[id]) toast("Chưa đủ mảnh ghép!");
        else if (gold < Items.FEE[id]) toast("Không đủ vàng!");
        else { frag[id] -= Items.FRAG[id]; gold -= Items.FEE[id]; gear[id]++; toast("Rèn xong: " + Items.NAME[id]); }
        refresh();
    }

    private void travel(int mapId) {
        if (gold < TRAVEL_COST) { toast("Không đủ vàng (cần " + TRAVEL_COST + "g)"); return; }
        gold -= TRAVEL_COST;
        WorldMap m = getMap(mapId);
        state = MAP; lFromTitle = false;
        warp(mapId, m.spawnX, m.spawnY);
        toast(m.name);
    }

    private String listInfo() {
        if (lN == 0) return "";
        int id = lId[lSel];
        switch (lType) {
            case L_MAIN: return "Vàng: " + gold + "   Tuấn Lv" + tuan.lv + "   " + (map != null ? map.name : "");
            case L_STATUS: {
                Hero r = roster[id];
                return r.name + " Lv" + r.lv + "  HP " + r.hp + "/" + r.maxHp + "  MP " + r.mp + "/" + r.maxMp
                        + "  ATK " + (r.atk + r.bAtk) + "  DEF " + (r.def + r.bDef) + "  EXP " + r.exp + "/" + r.expNext;
            }
            case L_BAG:
                if (id == -1) return "Thuốc HP: hồi 30% máu tối đa (ít nhất 60).";
                if (id == -2) return "Thuốc MP: hồi 40% MP tối đa.";
                return id > 0 ? Items.info(id) : "Bảng hiển thị toàn bộ vật phẩm, trang bị và mảnh thu thập.";
            case L_SHOP: return id == -1 ? "Thuốc HP: hồi 30%." : (id == -2 ? "Thuốc MP: hồi 40%." : Items.info(id));
            case L_SMITH: return Items.info(id) + " Đang có " + frag[id] + " mảnh.";
            case L_NPC:
                if (id >= 0) return Quests.REASON[id] + " Thưởng:" + qReward(id);
                return id == -1 ? "Gom đủ mảnh ghép rồi đến đây rèn." : "";
            case L_JOURNAL: return id >= 0 ? Quests.REASON[id] + " | " + qProgress(id) : "";
            case L_ARCADE: return "EXP & Vàng nhận theo chuỗi dài nhất trong lượt chơi!";
            case L_MODE_HERO: return "Chọn nhân vật tham gia chế độ này.";
            case L_CHEAT: return "Menu hỗ trợ test nhanh game.";
        }
        return "";
    }

    // ================================================================ lưu / tải

    private boolean checkSave() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgsave", false);
            int n = rs.getNumRecords(); rs.closeRecordStore();
            return n > 0;
        } catch (Exception e) { return false; }
    }

    private void deleteSave() {
        try { RecordStore.deleteRecordStore("rpgsave"); } catch (Exception e) {}
        hasSave = false; toast("Đã xóa dữ liệu lưu"); refresh();
    }

    private void saveGame() {
        if (map == null || tuan == null) return;
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bo);
            o.writeInt(5);
            o.writeInt(st); o.writeInt(gold); o.writeInt(potions); o.writeInt(mpots);
            o.writeInt(towerFloor); o.writeInt(arenaWins);
            for (int i = 0; i < 6; i++) o.writeInt(heroTowerFloor[i]);
            o.writeInt(targetLairLv); o.writeBoolean(allOutWar);
            o.writeInt(coopPartner); o.writeInt(coopLeft); o.writeInt(coopQuest);
            for (int i = 0; i < Items.N; i++) { o.writeInt(gear[i]); o.writeInt(frag[i]); }
            for (int i = 0; i < Quests.N; i++) { o.writeInt(qs[i]); o.writeInt(qp[i]); }
            for (int i = 0; i < WorldMap.N; i++) o.writeInt(mapKills[i]);
            o.writeInt(map.id); o.writeInt(px); o.writeInt(py);
            for (int i = 0; i < roster.length; i++) roster[i].write(o);
            byte[] b = bo.toByteArray();
            RecordStore rs = RecordStore.openRecordStore("rpgsave", true);
            if (rs.getNumRecords() == 0) rs.addRecord(b, 0, b.length);
            else rs.setRecord(1, b, 0, b.length);
            rs.closeRecordStore();
            hasSave = true; toast("Đã lưu game");
        } catch (Exception e) { toast("Lưu game thất bại"); }
    }

    private void loadGame() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgsave", false);
            byte[] b = rs.getRecord(1); rs.closeRecordStore();
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(b));
            int ver = in.readInt();
            if (ver != 5) { hasSave = false; toast("Bản lưu cũ, hãy chơi mới"); openRoot(L_TITLE, 0); return; }
            st = in.readInt(); gold = in.readInt(); potions = in.readInt(); mpots = in.readInt();
            towerFloor = in.readInt(); arenaWins = in.readInt();
            for (int i = 0; i < 6; i++) heroTowerFloor[i] = in.readInt();
            targetLairLv = in.readInt(); allOutWar = in.readBoolean();
            coopPartner = in.readInt(); coopLeft = in.readInt(); coopQuest = in.readInt();
            for (int i = 0; i < Items.N; i++) { gear[i] = in.readInt(); frag[i] = in.readInt(); }
            for (int i = 0; i < Quests.N; i++) { qs[i] = in.readInt(); qp[i] = in.readInt(); }
            for (int i = 0; i < WorldMap.N; i++) mapKills[i] = in.readInt();
            int mid = in.readInt(), x = in.readInt(), y = in.readInt();
            for (int i = 0; i < roster.length; i++) { roster[i] = Hero.make(i); roster[i].read(in); }
            tuan = roster[0]; love = false; lastLost = false; nextTeam = null; coopX2 = false; pdir = 1;
            lFromTitle = false; state = MAP; warp(mid, x, y); toast("Đã tải game");
        } catch (Exception e) { hasSave = false; toast("Không tải được dữ liệu"); openRoot(L_TITLE, 0); }
    }

    private void saveSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgset", true);
            byte[] b = new byte[] {(byte) speed, (byte) (autosave ? 1 : 0)};
            if (rs.getNumRecords() == 0) rs.addRecord(b, 0, 2); else rs.setRecord(1, b, 0, 2);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    private void loadSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore("rpgset", false);
            byte[] b = rs.getRecord(1); rs.closeRecordStore();
            speed = clamp(b[0], 0, 2); autosave = b[1] != 0;
        } catch (Exception e) {}
    }

    // ================================================================ kịch bản

    private void runScript(int id, int ret) {
        script = Story.S[id]; sp = 0; cutReturn = ret; cutBg = 0; cutName = ""; cutText = ""; flashT = 0;
        state = CUT; held = 0; nextLine();
    }

    private void nextLine() {
        while (script != null && sp < script.length) {
            String l = script[sp++];
            if (l.charAt(0) == '@') exec(l.substring(1));
            else {
                int bar = l.indexOf('|');
                cutName = l.substring(0, bar); cutText = l.substring(bar + 1);
                return;
            }
        }
        if (script != null) { script = null; state = cutReturn; held = 0; }
    }

    private int waveLevel(int lv) { return lv > 0 ? lv : Math.max(1, tuan.lv); }

    private void exec(String c) {
        String[] a = parts(c);
        String cmd = a[0];
        if (cmd.equals("flash")) flashT = 420;
        else if (cmd.equals("bg")) cutBg = toInt(a[1]);
        else if (cmd.equals("map")) warp(toInt(a[1]), toInt(a[2]), toInt(a[3]));
        else if (cmd.equals("st")) { st = toInt(a[1]); if (map != null) spawnEntities(); }
        else if (cmd.equals("heal")) healParty(toInt(a[1]));
        else if (cmd.equals("love")) love = toInt(a[1]) == 1;
        else if (cmd.equals("leave")) { nextTeam = null; }
        else if (cmd.equals("team")) {
            nextTeam = new int[a.length - 1];
            for (int i = 1; i < a.length; i++) nextTeam[i - 1] = toInt(a[i]);
        } else if (cmd.equals("gold")) gold += toInt(a[1]);
        else if (cmd.equals("potion")) potions += toInt(a[1]);
        else if (cmd.equals("item")) gear[toInt(a[1])]++;
        else if (cmd.equals("qdone")) qs[toInt(a[1])] = 3;
        else if (cmd.equals("autoequip")) {
            Hero t = roster[toInt(a[1])];
            for (int i = 1; i < Items.N; i++) if (gear[i] > 0 && t.lv >= Items.REQ[i]) {
                gear[i]--; int old = t.equip(i); if (old > 0) gear[old]++;
            }
        } else if (cmd.equals("iflost")) {
            if (lastLost) { script = Story.S[toInt(a[1])]; sp = 0; }
        } else if (cmd.equals("battle")) {
            script = null; bKind = 0; battleEntity = -1; rType = 0; rA = toInt(a[1]);
            Monster[] fs = (map != null && map.id == 5) || rA == 17 ? Monster.lairGroup(rA, tuan.lv) : Monster.group(rA);
            startBattle(fs, toInt(a[2]), a.length > 3 ? toInt(a[3]) : 0);
        } else if (cmd.equals("wave")) {
            script = null; bKind = 0; battleEntity = -1; rType = 1; rA = waveLevel(toInt(a[1])); rB = toInt(a[2]);
            startBattle(Monster.wave(rA, rB), toInt(a[3]), a.length > 4 ? toInt(a[4]) : 0);
        } else if (cmd.equals("ending")) { script = null; state = END; }
    }

    // ================================================================ chiến đấu

    private Hero actor() { return bt[bActor]; }
    private boolean tuanIn() { for (int i = 0; i < bt.length; i++) if (bt[i] == tuan) return true; return false; }
    private boolean allDown() { for (int i = 0; i < bt.length; i++) if (bt[i].alive()) return false; return true; }
    private boolean allFoesDead() { for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) return false; return true; }
    private int livingFoes() { int n = 0; for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) n++; return n; }
    private int firstLivingFoe() { for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) return i; return 0; }
    private int heroIndex(Hero t) { for (int i = 0; i < bt.length; i++) if (bt[i] == t) return i; return 0; }
    private int atkOf(Hero hr) { int a = hr.atk + hr.bAtk; return (hr == tuan && love) ? a * 7 / 5 : a; }
    private int defOf(Hero hr) { int d = hr.def + hr.bDef; return (hr == tuan && love) ? d * 5 / 4 : d; }
    private int[] skd(Hero hr, int i) { return Hero.SKD[hr.kind][i]; }
    private int skillCost(Hero hr, int i) { int c = skd(hr, i)[0]; return (hr == tuan && love) ? Math.max(1, c / 2) : c; }

    private Hero[] buildTeam(int[] idx) {
        Hero[] t = idx != null ? new Hero[idx.length] : new Hero[] {tuan};
        if (idx != null) for (int i = 0; i < idx.length; i++) t[i] = roster[idx[i]];
        for (int i = 0; i < t.length; i++) if (t[i].hp <= 0) t[i].hp = 1;
        return t;
    }

    private int panelH() { return 2 * (font.getHeight() + 4) + 8; }

    private void slot(boolean hero, int i, int n, int[] o) {
        int sh = h - panelH(), yb = sh - 12, ya = yb - 76;
        if (hero) {
            int c1 = w * 62 / 100, c2 = w * 87 / 100;
            if (n == 1) { o[0] = w * 75 / 100; o[1] = yb; }
            else if (n == 2) { o[0] = i == 0 ? c1 : c2; o[1] = i == 0 ? yb : yb - 24; }
            else if (n == 3) {
                if (i == 0) { o[0] = c1; o[1] = yb; } else if (i == 1) { o[0] = c2; o[1] = yb; }
                else { o[0] = (c1 + c2) / 2; o[1] = ya; }
            } else { o[0] = (i % 2 == 0) ? c1 : c2; o[1] = (i < 2) ? yb : ya; }
        } else {
            if (n == 1) { o[0] = w * 25 / 100; o[1] = yb - 8; }
            else if (n == 2) { o[0] = i == 0 ? w * 16 / 100 : w * 38 / 100; o[1] = i == 0 ? yb - 26 : yb; }
            else {
                if (i == 0) { o[0] = w * 14 / 100; o[1] = ya + 16; }
                else if (i == 1) { o[0] = w * 28 / 100; o[1] = yb; }
                else { o[0] = w * 43 / 100; o[1] = ya + 16; }
            }
        }
    }

    private int foeSize(int i) {
        int sh = h - panelH();
        return foes.length == 1 ? Math.min(foes[i].size, sh - 80) : Math.min(foes[i].size, 48);
    }

    private void floatAt(int cx, int top, String s, int col) {
        int i = fHead; fHead = (fHead + 1) % MAXF;
        fX[i] = cx; fY[i] = top; fS[i] = s; fCol[i] = col; fAge[i] = 0;
    }

    private void floatFoe(int i, String s, int col) {
        int[] o = new int[2]; slot(false, i, foes.length, o);
        floatAt(o[0], o[1] - foeSize(i), s, col);
    }

    private void floatHero(Hero t, String s, int col) {
        int[] o = new int[2]; slot(true, heroIndex(t), bt.length, o);
        floatAt(o[0], o[1] - HERO_H, s, col);
    }

    private void clearFloats() { for (int i = 0; i < MAXF; i++) fS[i] = null; }
    private void anim(int ms, int after) { bPhase = B_ANIM; bTimer = ms * (speed == 0 ? 140 : (speed == 1 ? 100 : 60)) / 100; bAfter = after; }
    private void banner(String s, int ms) { banner = s; bannerT = ms; }
    private void waitOk(String s, int after) { bMsg = s; bAfter = after; bPhase = B_MSG; }

    private boolean battleWon;
    private boolean[] bBlock = new boolean[4];

    private void startBattle(Monster[] fs, int next, int mode) {
        foes = fs; battleNext = next; lossMode = mode; bExplicit = (nextTeam != null);
        bt = buildTeam(nextTeam); nextTeam = null;
        for (int i = 0; i < 6; i++) { for (int k = 0; k < 4; k++) heroCd[i][k] = 0; heroStun[i] = false; }
        potBackup = potions; bShield = 0; bRound = 0; bFoeIdx = 0; battleWon = false;
        clearFloats(); state = BATTLE; held = 0;
        banner(fs.length == 1 ? fs[0].name + " xuất hiện!" : "Có " + fs.length + " quái vật!", 1000);
        anim(1000, A_START);
    }

    private void updateBattle(int dt, int pr) {
        if (bannerT > 0) bannerT -= dt;
        switch (bPhase) {
            case B_ANIM: bTimer -= dt; if ((pr & K_OK) != 0 && bTimer > 150) bTimer = 150; if (bTimer <= 0) proceed(bAfter); break;
            case B_MSG: if ((pr & K_OK) != 0) proceed(bAfter); break;
            case B_SKILL: updateSkillMenu(pr); break;
            case B_TARGET: updateTarget(pr); break;
            default: updateBattleMenu(pr); break;
        }
    }

    private void proceed(int a) {
        switch (a) {
            case A_START: beginRound(); break;
            case A_MENU: bPhase = B_MENU; break;
            case A_NEXT: nextActor(); break;
            case A_ENEMY: enemyStep(); break;
            case A_ROUND: if (love && tuanIn() && tuan.alive()) healHero(tuan, tuan.maxHp * 4 / 100); beginRound(); break;
            case A_WIN: showWin(); break;
            case A_LOSE:
                if (lossMode == 1) { banner("Cả đội gục ngã...", 1200); anim(1200, A_LOSEDO); }
                else waitOk("Cả đội đã gục ngã...", A_LOSEDO);
                break;
            case A_LOSEDO:
                if (lossMode == 1) leaveBattle(true);
                else if (lossMode == 2) startBattle(Monster.wave(rA, rB), battleNext, 2);
                else state = OVER;
                break;
            case A_EXIT: leaveBattle(false); break;
        }
    }

    private void beginRound() {
        bRound++; bActor = 0;
        while (bActor < bt.length - 1 && !bt[bActor].alive()) bActor++;
        beginTurn();
    }

    private void beginTurn() {
        Hero a = actor(); bSupportUsed = false;
        if (heroStun[a.kind]) { heroStun[a.kind] = false; floatHero(a, "Choáng!", 0xFFFF66); anim(650, A_NEXT); return; }
        for (int k = 0; k < 4; k++) { bBlock[k] = heroCd[a.kind][k] > 0; if (heroCd[a.kind][k] > 0) heroCd[a.kind][k]--; }
        bSel = 0; bPhase = B_MENU;
    }

    private void nextActor() {
        bActor++;
        while (bActor < bt.length && !bt[bActor].alive()) bActor++;
        if (bActor >= bt.length) startEnemyPhase(); else beginTurn();
    }

    private void leaveBattle(boolean lost) {
        int n = battleNext; battleNext = -1;
        if (battleEntity >= 0) {
            if (battleWon) { eon[battleEntity] = false; ecd[battleEntity] = 9000; contactCd = 900; }
            else contactCd = 1800;
        }
        battleEntity = -1; battleWon = false; bKind = 0; coopX2 = false; foes = null; moveCd = 250; lastLost = lost;
        for (int i = 0; i < roster.length; i++) if (roster[i].hp <= 0) roster[i].hp = 1;
        state = MAP;
        if (n >= 0) runScript(n, MAP);
    }

    private void updateBattleMenu(int pr) {
        if ((pr & (K_LEFT | K_RIGHT)) != 0) bSel ^= 1;
        if ((pr & (K_UP | K_DOWN)) != 0) bSel ^= 2;
        if ((pr & K_OK) != 0) chooseOption(bSel);
    }

    private boolean canPotion() { return tuanIn() && potions > 0 && !bSupportUsed; }

    private void chooseOption(int i) {
        if (i == 0) startTarget(0, 1);
        else if (i == 1) { bSkSel = 0; bPhase = B_SKILL; }
        else if (i == 2) {
            if (!tuanIn()) banner("Chỉ dùng thuốc khi có Tuấn!", 1000);
            else if (potions <= 0) banner("Hết thuốc!", 900);
            else if (bSupportUsed) banner("Đã dùng thuốc lượt này!", 900);
            else startTarget(2, 2);
        } else {
            if (foes[0].boss != 0) banner("Không thể bỏ chạy!", 900);
            else if (U.rnd(100) < 60) { banner("Chạy thoát!", 800); anim(800, A_EXIT); }
            else { banner("Chạy không thoát!", 800); anim(800, A_NEXT); }
        }
    }

    private int skillNeeds(int e) { return (e == Hero.E_SINGLE || e == Hero.E_STUN) ? 1 : (e == Hero.E_HEAL ? 2 : 0); }

    private void updateSkillMenu(int pr) {
        Hero a = actor(); int n = a.skillCount();
        if ((pr & K_BACK) != 0) { bPhase = B_MENU; return; }
        if ((pr & (K_LEFT | K_UP)) != 0) bSkSel = (bSkSel + n - 1) % n;
        if ((pr & (K_RIGHT | K_DOWN)) != 0) bSkSel = (bSkSel + 1) % n;
        if ((pr & K_OK) != 0) {
            int[] d = skd(a, bSkSel);
            if (bBlock[bSkSel]) banner("Chiêu đang hồi!", 900);
            else if (a.mp < skillCost(a, bSkSel)) banner("Không đủ MP!", 900);
            else { bSkill = bSkSel; int need = skillNeeds(d[2]); if (need == 0) execAction(1, -1); else startTarget(1, need); }
        }
    }

    private void startTarget(int act, int mode) {
        bAct = act; bTMode = mode;
        if (mode == 1) {
            if (livingFoes() <= 1) { execAction(act, firstLivingFoe()); return; }
            bTarget = firstLivingFoe();
        } else {
            int cnt = 0, best = -1;
            for (int i = 0; i < bt.length; i++) if (bt[i].alive()) { cnt++; if (best < 0 || bt[best].hp > bt[i].hp) best = i; }
            if (cnt <= 1) { execAction(act, Math.max(0, best)); return; }
            bTarget = best;
        }
        bPhase = B_TARGET;
    }

    private void updateTarget(int pr) {
        if ((pr & K_BACK) != 0) { bPhase = (bAct == 1) ? B_SKILL : B_MENU; return; }
        int n = bTMode == 1 ? foes.length : bt.length;
        int dir = ((pr & (K_LEFT | K_UP)) != 0) ? -1 : (((pr & (K_RIGHT | K_DOWN)) != 0) ? 1 : 0);
        if (dir != 0) {
            for (int k = 0; k < n; k++) {
                bTarget = (bTarget + dir + n) % n;
                if (bTMode == 1 ? foes[bTarget].hp > 0 : bt[bTarget].alive()) break;
            }
        }
        if ((pr & K_OK) != 0) execAction(bAct, bTarget);
    }

    private void execAction(int act, int tgt) {
        Hero a = actor();
        if (act == 0) { hitFoe(tgt, dmgCalc(atkOf(a), foes[tgt].def)); afterHeroAction(); }
        else if (act == 1) doSkill(a, bSkill, tgt);
        else { potions--; bSupportUsed = true; healHero(bt[tgt], Math.max(60, bt[tgt].maxHp * 30 / 100)); anim(700, A_MENU); }
    }

    private void afterHeroAction() { if (allFoesDead()) anim(800, A_WIN); else anim(700, A_NEXT); }
    private int skillDmg(Hero a, int power, Monster f) { return dmgCalc(atkOf(a) * power / 100, f.def); }

    private void doSkill(Hero a, int idx, int tgt) {
        int[] d = skd(a, idx);
        a.mp -= skillCost(a, idx); heroCd[a.kind][idx] = d[1];
        banner(Hero.SKN[a.kind][idx] + "!", 800);
        int power = (a == tuan && love) ? d[3] * 70 / 100 : d[3];
        switch (d[2]) {
            case Hero.E_SINGLE: hitFoe(tgt, skillDmg(a, power, foes[tgt])); break;
            case Hero.E_ALL: for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) hitFoe(i, skillDmg(a, power, foes[i])); break;
            case Hero.E_BLEED:
                for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) {
                    hitFoe(i, skillDmg(a, power, foes[i])); foes[i].bleedLeft = 2; foes[i].bleedDmg = Math.max(1, atkOf(a) * 30 / 100);
                }
                break;
            case Hero.E_HEAL: healHero(bt[tgt], (30 + a.lv * 10) * power / 100); break;
            case Hero.E_HEALALL: for (int i = 0; i < bt.length; i++) if (bt[i].alive()) healHero(bt[i], (30 + a.lv * 10) * power / 100); break;
            case Hero.E_SHIELD: bShield = Math.max(bShield, power); for (int i = 0; i < bt.length; i++) if (bt[i].alive()) floatHero(bt[i], "Giáp", 0x66CCFF); break;
            case Hero.E_STUN:
                hitFoe(tgt, skillDmg(a, power / 2, foes[tgt]));
                if (!foes[tgt].rigged && foes[tgt].hp > 0) { foes[tgt].stun = 1; floatFoe(tgt, "Choáng!", 0xFFFF66); }
                break;
            default:
                for (int i = 0; i < foes.length; i++) if (foes[i].hp > 0) {
                    hitFoe(i, skillDmg(a, power / 2, foes[i]));
                    if (!foes[i].rigged && foes[i].hp > 0) { foes[i].stun = 1; floatFoe(i, "Choáng!", 0xFFFF66); }
                }
                break;
        }
        afterHeroAction();
    }

    private void hitFoe(int i, int d) {
        Monster f = foes[i]; f.hp -= d;
        int floor = (f.boss == 6 && !love) ? f.maxHp * 85 / 100 : (f.rigged ? f.maxHp * 70 / 100 : 0);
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
        int before = t.hp; t.hp = Math.min(t.maxHp, t.hp + amt);
        floatHero(t, "+" + (t.hp - before), 0x44DD66);
    }

    private Hero pickTarget() {
        int n = 0; for (int i = 0; i < bt.length; i++) if (bt[i].alive()) n++;
        if (n == 0) return null;
        int k = U.rnd(n);
        for (int i = 0; i < bt.length; i++) if (bt[i].alive()) { if (k == 0) return bt[i]; k--; }
        return bt[0];
    }

    private boolean teamLost() { return tuanIn() ? !tuan.alive() : allDown(); }

    private void startEnemyPhase() {
        bFoeIdx = 0; boolean rig = false;
        for (int i = 0; i < foes.length; i++) if (foes[i].rigged && foes[i].hp > 0) rig = true;
        if (rig && bRound >= RIG_ROUNDS) {
            for (int i = 0; i < bt.length; i++) { if (bt[i].alive()) floatHero(bt[i], "-" + bt[i].hp, 0xFF4040); bt[i].hp = 0; }
            anim(1000, A_LOSE); return;
        }
        enemyStep();
    }

    private void enemyStep() {
        while (bFoeIdx < foes.length && foes[bFoeIdx].hp <= 0) bFoeIdx++;
        if (bFoeIdx >= foes.length) { if (bShield > 0) bShield = 0; proceed(A_ROUND); return; }
        int fi = bFoeIdx++; Monster f = foes[fi];
        if (f.bleedLeft > 0) {
            f.bleedLeft--; hitFoe(fi, f.bleedDmg);
            if (allFoesDead()) { anim(800, A_WIN); return; }
            if (f.hp <= 0) { anim(500, A_ENEMY); return; }
        }
        if (f.stun > 0) { f.stun--; floatFoe(fi, "Choáng!", 0xFFFF66); anim(650, A_ENEMY); return; }
        boolean useSk = false;
        if (f.cdLeft > 0) f.cdLeft--; else if (f.skill != Monster.SK_NONE && U.rnd(100) < 55) useSk = true;
        if (useSk) {
            f.cdLeft = f.skillCd; banner(f.skillName + "!", 900);
            if (f.skill == Monster.SK_HEAL) {
                int before = f.hp; f.hp = Math.min(f.maxHp, f.hp + f.maxHp / 5); floatFoe(fi, "+" + (f.hp - before), 0x44DD66);
            } else if (f.skill == Monster.SK_SWEEP) {
                for (int i = 0; i < bt.length; i++) if (bt[i].alive()) hitHero(bt[i], dmgCalc(f.atk * 9 / 10, defOf(bt[i])));
            } else {
                Hero t = pickTarget();
                if (t != null) {
                    hitHero(t, dmgCalc(f.atk * (f.skill == Monster.SK_HEAVY ? 17 : 10) / 10, defOf(t)));
                    if (f.skill == Monster.SK_STUN && t.alive()) { heroStun[t.kind] = true; floatHero(t, "Choáng!", 0xFFFF66); }
                }
            }
        } else {
            int fatk = (f.boss == 6 && !love) ? f.atk * 3 / 2 : f.atk;
            for (int k = 0; k < Math.max(1, f.hits); k++) {
                Hero t = pickTarget(); if (t == null) break;
                hitHero(t, dmgCalc(fatk, defOf(t)));
            }
        }
        if (teamLost()) {
            if (tuanIn() && foes[0].boss == 6 && !love) { startLove(); return; }
            anim(900, A_LOSE); return;
        }
        anim(750, A_ENEMY);
    }

    private void showWin() {
        int ex = 0, gd = 0;
        for (int i = 0; i < foes.length; i++) { ex += foes[i].exp; gd += foes[i].gold; }
        gold += gd;
        int cnt = 0; for (int i = 0; i < bt.length; i++) if (bExplicit || bt[i] == tuan) cnt++;
        int share = cnt > 0 ? ex / cnt : 0; if (ex > 0 && share < 1) share = 1;
        String m = "THẮNG!\n+" + share + " EXP" + (gd > 0 ? "  +" + gd + "g" : "");
        for (int i = 0; i < bt.length && share > 0; i++) {
            Hero r = bt[i]; if (!(bExplicit || r == tuan)) continue;
            int amt = (coopX2 && r != tuan) ? share * 2 : share;
            if (r.addExp(amt) > 0) m += "\n" + r.name + " lên Lv" + r.lv + "!";
        }
        if (foes[0].boss == 0) {
            for (int i = 0; i < foes.length; i++) {
                if (U.rnd(100) < 12) potions++;
                if (tuan.lv >= 10 && U.rnd(100) < 8) {
                    int f = Items.dropFrag(tuan.lv);
                    if (f > 0) { frag[f]++; m += "\nNhặt mảnh " + Items.NAME[f]; }
                }
                qKill(map.id);
            }
        }
        if (coopX2 && battleEntity >= 0 && coopQuest >= 0) {
            coopLeft--; qp[coopQuest]++;
            if (coopLeft <= 0) { qs[coopQuest] = 2; coopPartner = -1; coopQuest = -1; m += "\nXong nhiệm vụ cùng luyện!"; }
        }
        if (bKind == 1) {
            heroTowerFloor[modeHero]++;
            if (modeHero == 0) towerFloor = heroTowerFloor[0];
            int g = 30 + 15 * heroTowerFloor[modeHero]; gold += g;
            m += "\nTháp (" + roster[modeHero].name + "): Tầng " + heroTowerFloor[modeHero] + " (+" + g + "g)";
        } else if (bKind == 2) {
            arenaWins++; int g = 60 + roster[modeHero].lv * 8; gold += g;
            m += "\nĐấu trường: +" + g + "g";
        }
        qCheck(); battleWon = true; waitOk(m, A_EXIT);
    }

    private void startLove() {
        love = true; tuan.hp = tuan.maxHp; tuan.mp = tuan.maxMp;
        if (potions < potBackup) potions = potBackup;
        for (int k = 0; k < 4; k++) heroCd[0][k] = 0;
        banner("Sức mạnh tình yêu bùng cháy!", 1600);
        anim(1200, A_ROUND);
        runScript(Story.S_LOVE, BATTLE);
    }

    private void revive() {
        gold /= 2; love = false; battleNext = -1; battleEntity = -1; battleWon = false;
        bKind = 0; coopX2 = false; foes = null; nextTeam = null;
        for (int i = 0; i < roster.length; i++) { roster[i].hp = Math.max(1, roster[i].maxHp / 2); roster[i].mp = roster[i].maxMp / 2; }
        warp(WorldMap.VILLAGE, 28, 12); state = MAP;
        toast("Bạn tỉnh lại, mất nửa số vàng.");
    }

    // ================================================================ vẽ

    private void render() {
        Graphics g = getGraphics(); g.setFont(font);
        switch (state) {
            case TITLE: case LIST: drawList(g); break;
            case MAP: drawMap(g); break;
            case BATTLE: drawBattle(g); break;
            case MINI: drawMini(g); break;
            case CUT: drawCut(g); break;
            case OVER: drawOver(g); break;
            case END: drawEnd(g); break;
        }
        flushGraphics();
    }

    private void drawCenter(Graphics g, String s, int y) { g.drawString(s, w / 2, y, Graphics.TOP | Graphics.HCENTER); }

    private void drawBar(Graphics g, int x, int y, int wd, int ht, int v, int max, int color) {
        g.setColor(0x333333); g.fillRect(x, y, wd, ht);
        if (max > 0 && v > 0) { g.setColor(color); g.fillRect(x, y, Math.max(1, wd * v / max), ht); }
        g.setColor(0xFFFFFF); g.drawRect(x, y, wd, ht);
    }

    private void tiny(Graphics g, String s, int x, int y, int col) {
        g.setColor(col);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i); int idx = ch == '/' ? 10 : ch - '0';
            if (idx < 0 || idx > 10) continue;
            String d = DIG[idx];
            for (int r = 0; r < 5; r++) for (int c = 0; c < 3; c++) if (d.charAt(r * 3 + c) == '1') g.fillRect(x + c, y + r, 1, 1);
            x += 4;
        }
    }

    private int tinyW(String s) { return s.length() * 4 - 1; }

    private int drawWrappedMax(Graphics g, String s, int x, int y, int maxW, int maxLines) {
        int fh = font.getHeight(), i = 0, n = s.length(), lines = 0; String line = "";
        while (i < n && lines < maxLines) {
            int sp2 = s.indexOf(' ', i); if (sp2 < 0) sp2 = n;
            String word = s.substring(i, sp2);
            String test = line.length() == 0 ? word : line + " " + word;
            if (font.stringWidth(test) > maxW && line.length() > 0) { g.drawString(line, x, y, TL); y += fh; lines++; line = word; }
            else line = test;
            i = sp2 + 1;
        }
        if (line.length() > 0 && lines < maxLines) { g.drawString(line, x, y, TL); y += fh; }
        return y;
    }

    private void drawMini(Graphics g) {
        int fh = font.getHeight();
        g.setColor(0x101828); g.fillRect(0, 0, w, h);
        g.setColor(0xFFDD33);
        String title = miniType == 0 ? "XẾP GẠCH" : (miniType == 1 ? "LẬT THẺ BÀI" : (miniType == 2 ? "PHÍM THEO LƯỢT" : "BẤM ĐÚNG NHỊP"));
        drawCenter(g, title + " | Chuỗi: " + mgStreak + " (Max " + mgBest + ")", 6);
        if (miniType == 0) {
            int bx = w / 2 - 50, by = 36;
            for (int c = 0; c < 5; c++) {
                g.setColor(0x334466); g.drawRect(bx + c * 20, by, 19, 120);
                for (int r = 0; r < mgCols[c]; r++) {
                    g.setColor(0x44AA66); g.fillRect(bx + c * 20 + 2, by + 100 - r * 20 + 2, 16, 16);
                }
            }
            g.setColor(0xFFDD33); g.fillRect(bx + mgBrickX * 20 + 2, by + mgBrickY * 16 + 2, 16, 16);
            drawCenter(g, "Trái/Phải: chuyển cột | OK: thả nhanh", h - fh - 6);
        } else if (miniType == 1) {
            int sx = w / 2 - 80, sy = 40;
            String[] sym = {"A", "B", "C", "D"};
            for (int i = 0; i < 8; i++) {
                int x = sx + (i % 4) * 40, y = sy + (i / 4) * 44;
                g.setColor(i == mgSelCard ? 0xFFDD33 : 0x8888CC); g.drawRect(x, y, 36, 38);
                if (mgOpen[i] || mgMatch[i]) {
                    g.setColor(mgMatch[i] ? 0x226633 : 0x335588); g.fillRect(x + 2, y + 2, 33, 35);
                    g.setColor(0xFFFFFF); g.drawString(sym[mgCards[i]], x + 18, y + 12, Graphics.TOP | Graphics.HCENTER);
                } else {
                    g.setColor(0x222233); g.fillRect(x + 2, y + 2, 33, 35);
                    g.setColor(0xAAAAAA); g.drawString("?", x + 18, y + 12, Graphics.TOP | Graphics.HCENTER);
                }
            }
            drawCenter(g, "Di chuyển + OK để lật cặp giống nhau", h - fh - 6);
        } else if (miniType == 2) {
            String[] dirs = {"↑", "↓", "←", "→"};
            String s = "";
            for (int i = 0; i < mgSeqLen; i++) s += (i < mgSeqPos ? "[" + dirs[mgSeq[i]] + "] " : dirs[mgSeq[i]] + " ");
            g.setFont(big); g.setColor(0xFFFFFF); drawCenter(g, s, h / 2 - 10); g.setFont(font);
            drawCenter(g, "Bấm đúng thứ tự phím mũi tên!", h - fh - 6);
        } else {
            int barX = 30, barW = w - 60, barY = h / 2 - 10;
            g.setColor(0x333344); g.fillRect(barX, barY, barW, 20);
            g.setColor(0x33CC55); g.fillRect(barX + barW * (mgTargetPos - 10) / 100, barY, barW * 20 / 100, 20);
            g.setColor(0xFFDD33); g.fillRect(barX + barW * mgCursor / 100 - 3, barY - 4, 6, 28);
            drawCenter(g, "Bấm OK khi vạch vàng chạm vùng xanh!", h - fh - 6);
        }
    }

    private void drawList(Graphics g) {
        int fh = font.getHeight();
        if (state == TITLE) {
            g.setColor(0x101830); g.fillRect(0, 0, w, h);
            g.setColor(0x223366); g.fillRect(0, h * 2 / 3, w, h - h * 2 / 3);
            g.setFont(big); g.setColor(0xFFDD33); drawCenter(g, "LỜI TIÊN TRI", h / 12);
            g.setFont(font); g.setColor(0xAAAAFF); drawCenter(g, "Tuấn & Hoa", h / 12 + big.getHeight() + 2);
            Image t1 = Sprites.personBig(0, 48, 72, false), t2 = Sprites.personBig(1, 48, 72, false);
            if (t1 != null) g.drawImage(t1, 14, h * 34 / 100, TL);
            if (t2 != null) g.drawImage(t2, w - 62, h * 34 / 100, TL);
            int y = h * 32 / 100;
            for (int i = 0; i < lN; i++) {
                g.setColor(!lOn[i] ? 0x666666 : (i == lSel ? 0xFFDD33 : 0xFFFFFF));
                drawCenter(g, (i == lSel ? "> " : "  ") + lItems[i], y + i * (fh + 5));
            }
            g.setColor(0xAAAAAA);
            drawCenter(g, "D-pad/2468/WASD: chọn | OK/5/E: xác nhận", h - fh - 6);
            return;
        }
        g.setColor(0x101828); g.fillRect(0, 0, w, h);
        g.setFont(big); g.setColor(0xFFDD33); drawCenter(g, fit(lTitle, w - 8), 3); g.setFont(font);
        int top = big.getHeight() + 8, infoH = 4 * fh + 10, rows = listRows();
        g.setColor(0x8888CC); g.drawRect(3, top - 2, w - 7, rows * (fh + 3) + 4);
        for (int i = lTop; i < lN && i < lTop + rows; i++) {
            int y = top + (i - lTop) * (fh + 3);
            if (lType == L_BAG && (i & 1) == 0) { g.setColor(0x19253B); g.fillRect(5, y, w - 10, fh + 2); }
            g.setColor(!lOn[i] ? 0x666666 : (i == lSel ? 0xFFDD33 : 0xFFFFFF));
            g.drawString((i == lSel ? ">" : " ") + fit(lItems[i], w - 22), 7, y, TL);
        }
        int iy = top + rows * (fh + 3) + 6;
        g.setColor(0x8888CC); g.drawRect(3, iy, w - 7, infoH);
        g.setColor(0xAADDFF); drawWrappedMax(g, listInfo(), 7, iy + 4, w - 16, 4);
        g.setColor(0x999999); g.drawString("OK: chọn   Back: quay lại", 6, h - fh - 3, TL);
        if (toastTime > 0) {
            int tw = Math.min(w - 4, font.stringWidth(toastMsg) + 10);
            g.setColor(0x000000); g.fillRect((w - tw) / 2, h - fh * 2 - 10, tw, fh + 4);
            g.setColor(0xFFFF99); drawCenter(g, fit(toastMsg, w - 14), h - fh * 2 - 8);
        }
    }

    private void drawMap(Graphics g) {
        int mw = map.w * TS, mh = map.h * TS;
        int camX = (mw <= w) ? -(w - mw) / 2 : clamp(px * TS + TS / 2 - w / 2, 0, mw - w);
        int camY = (mh <= h) ? -(h - mh) / 2 : clamp(py * TS + TS / 2 - h / 2, 0, mh - h);
        g.setColor(0x000000); g.fillRect(0, 0, w, h);
        int fh = font.getHeight();
        int x0 = Math.max(0, camX / TS), y0 = Math.max(0, camY / TS);
        int x1 = Math.min(map.w - 1, (camX + w) / TS), y1 = Math.min(map.h - 1, (camY + h) / TS);
        for (int ty = y0; ty <= y1; ty++) for (int tx = x0; tx <= x1; tx++) drawTile(g, map.t[ty][tx], tx * TS - camX, ty * TS - camY, tx, ty);
        if (map.id == WorldMap.VILLAGE) {
            for (int i = 0; i < WorldMap.GATE_MAP.length; i++) {
                int sx = WorldMap.GATE_X[i] * TS - camX, sy = WorldMap.GATE_Y[i] * TS - camY;
                if (sx < -40 || sx > w + 40 || sy < -20 || sy > h + 20) continue;
                g.setColor(GCOL[i]); g.fillRect(sx + 3, sy + 3, 10, 10);
                String nm = WorldMap.NAME[WorldMap.GATE_MAP[i]];
                int ty = WorldMap.GATE_Y[i] == 0 ? sy + TS + 1 : sy - fh - 1;
                g.setColor(0xFFFFFF); g.drawString(nm, sx + TS / 2, ty, Graphics.TOP | Graphics.HCENTER);
            }
        }
        for (int i = 0; i < ME; i++) {
            if (!eon[i]) continue;
            int sx = ex[i] * TS - camX, sy = ey[i] * TS - camY;
            Image mi = Sprites.monster(Monster.nameOf(map.id, eidx[i]), Monster.colorOf(map.id, eidx[i]), 18);
            if (mi != null) g.drawImage(mi, sx - 1, sy - 2, TL);
            else { g.setColor(Monster.colorOf(map.id, eidx[i])); g.fillArc(sx + 1, sy + 2, 14, 13, 0, 360); }
        }
        for (int i = 0; i < Story.NPC.length; i++) {
            if (!npcVisible(i)) continue;
            int[] n = Story.NPC[i];
            int sx = n[1] * TS - camX, sy = n[2] * TS - camY;
            Image im = Sprites.person(NPCP[n[3]], 1, 0);
            if (im != null) g.drawImage(im, sx, sy - 8, TL);
            else { g.setColor(BODY[n[3]]); g.fillRect(sx + 3, sy + 7, 10, 8); }
            int sc = n[6];
            if (sc <= -100 && sc > -200) {
                int gv = -100 - sc;
                String mk = giverHas(gv, 2) ? "?" : (giverHas(gv, 0) ? "!" : null);
                if (mk != null) { g.setColor(0xFFDD33); g.drawString(mk, sx + TS / 2, sy - fh + 2, Graphics.TOP | Graphics.HCENTER); }
            }
        }
        Image hero = Sprites.person(0, pdir, walkT > 0 ? 1 + (stepN & 1) : 0);
        if (hero != null) g.drawImage(hero, px * TS - camX, py * TS - camY - 8, TL);
        g.setColor(0x000000); g.fillRect(0, 0, w, fh + 2);
        g.setColor(0xFFFFFF); g.drawString("Lv" + tuan.lv + " HP " + tuan.hp + "/" + tuan.maxHp + " MP " + tuan.mp + "/" + tuan.maxMp, 2, 1, TL);
        g.drawString(gold + "g", w - 2, 1, Graphics.TOP | Graphics.RIGHT);
        if (toastTime > 0 && state != CUT) {
            int tw = Math.min(w - 4, font.stringWidth(toastMsg) + 10);
            g.setColor(0x000000); g.fillRect((w - tw) / 2, h - fh - 8, tw, fh + 4);
            g.setColor(0xFFFF99); drawCenter(g, fit(toastMsg, w - 14), h - fh - 6);
        }
    }

    private void drawTile(Graphics g, int tile, int sx, int sy, int tx, int ty) {
        int baseColor = (map.base == WorldMap.FLOOR) ? map.cFloor : map.cGrass;
        if (tile == WorldMap.FLOOR) { g.setColor(map.cFloor); g.fillRect(sx, sy, TS, TS); }
        else if (tile == WorldMap.GRASS) { g.setColor(map.cGrass); g.fillRect(sx, sy, TS, TS); }
        else if (tile == WorldMap.WALL) { g.setColor(map.cBlock); g.fillRect(sx, sy, TS, TS); }
        else if (tile == WorldMap.WATER) { g.setColor(map.cBlock); g.fillRect(sx, sy, TS, TS); }
        else if (tile == WorldMap.TREE) { g.setColor(baseColor); g.fillRect(sx, sy, TS, TS); g.setColor(map.cBlock); g.fillArc(sx + 1, sy, 13, 12, 0, 360); }
        else if (tile == WorldMap.PORTAL) { g.setColor(0xFFDD33); g.fillRect(sx + 2, sy + 2, TS - 4, TS - 4); }
        else if (tile == WorldMap.INN) { g.setColor(0xCC3333); g.fillRect(sx + 1, sy + 2, 14, 12); }
        else if (tile == WorldMap.SHOP) { g.setColor(0x3366CC); g.fillRect(sx + 1, sy + 2, 14, 12); }
        else if (tile == WorldMap.TOWER) { g.setColor(0x888899); g.fillRect(sx + 4, sy + 2, 8, 13); }
        else if (tile == WorldMap.ARENA) { g.setColor(0xAA7744); g.fillArc(sx + 1, sy + 2, 14, 13, 0, 360); }
    }

    private void drawCut(Graphics g) {
        if (cutBg == 1) { g.setColor(0x000000); g.fillRect(0, 0, w, h); }
        else if (cutReturn == BATTLE && foes != null) drawBattle(g);
        else drawMap(g);
        int fh = font.getHeight(), bh = Math.max(fh * 5 + 10, h * 40 / 100), by = h - bh;
        g.setColor(0x000020); g.fillRect(0, by, w, bh);
        g.setColor(0xCCCCFF); g.drawRect(2, by + 2, w - 5, bh - 5);
        int y = by + 6;
        if (cutName.length() > 0) { g.setColor(0xFFDD33); g.drawString(cutName, 8, y, TL); y += fh + 2; }
        g.setColor(0xFFFFFF); drawWrappedMax(g, cutText, 8, y, w - 18, 4);
        if (flashT > 0 && ((flashT / 70) & 1) == 0) { g.setColor(0xFFFFFF); g.fillRect(0, 0, w, h); }
    }

    private void drawArrow(Graphics g, int cx, int y, int col) {
        g.setColor(col); g.fillTriangle(cx - 5, y, cx + 5, y, cx, y + 7);
    }

    private void drawFoe(Graphics g, int i) {
        Monster f = foes[i]; if (f.hp <= 0) return;
        int fh = font.getHeight();
        int[] o = new int[2]; slot(false, i, foes.length, o);
        int s = foeSize(i), cx = o[0], base = o[1], top = base - s;
        int human = Sprites.humanFor(f.name);
        Image im = human >= 0 ? Sprites.personFight(human, s * 2 / 3, s, false) : Sprites.monster(f.name, f.color, s);
        if (im != null) g.drawImage(im, cx - im.getWidth() / 2, top, TL);
        else { g.setColor(f.color); g.fillArc(cx - s / 2, top, s, s, 0, 360); }
        int bw = Math.max(46, Math.min(w * 28 / 100, s + 18));
        drawBar(g, cx - bw / 2, top - 8, bw, 5, f.hp, f.maxHp, 0xCC3333);
        // Thu nhỏ/cắt tên quái gọn trong thanh máu để KHÔNG BAO GIỜ mất số Lv
        String lvs = " L" + f.lv;
        String t = fit(f.name, Math.max(18, bw - font.stringWidth(lvs) + 8)) + lvs;
        g.setColor(0xFFFFFF);
        g.drawString(t, cx - font.stringWidth(t) / 2, top - 10 - fh, TL);
        if (bPhase == B_TARGET && bTMode == 1 && bTarget == i) drawArrow(g, cx, top - 20 - fh, 0xFF5050);
    }

    private void drawHeroB(Graphics g, int i) {
        Hero hr = bt[i]; int fh = font.getHeight();
        int[] o = new int[2]; slot(true, i, bt.length, o);
        int cx = o[0], base = o[1];
        Image im = Sprites.personFight(hr.kind, 24, 36, !hr.alive());
        if (im != null) g.drawImage(im, cx - 12, base - 36, TL);
        int bw = 60, infoTop = base - HERO_H - (fh + 20) - 4;
        g.setColor(hr.alive() ? 0xFFFFFF : 0x888888);
        String t = fit(hr.name, 46) + " L" + hr.lv;
        g.drawString(t, cx - font.stringWidth(t) / 2, infoTop, TL);
        int y1 = infoTop + fh + 1;
        drawBar(g, cx - bw / 2, y1, bw, 7, hr.hp, hr.maxHp, 0x33BB33);
        tiny(g, hr.hp + "/" + hr.maxHp, cx - tinyW(hr.hp + "/" + hr.maxHp) / 2, y1 + 1, 0xFFFFFF);
        drawBar(g, cx - bw / 2, y1 + 8, bw, 7, hr.mp, hr.maxMp, 0x3377DD);
        tiny(g, hr.mp + "/" + hr.maxMp, cx - tinyW(hr.mp + "/" + hr.maxMp) / 2, y1 + 9, 0xFFFFFF);
        if ((bPhase == B_MENU || bPhase == B_SKILL || bPhase == B_TARGET) && bActor == i) drawArrow(g, cx, infoTop - 10, 0xFFDD33);
        if (bPhase == B_TARGET && bTMode == 2 && bTarget == i) drawArrow(g, cx, infoTop - 10, 0x44DD66);
    }

    private void drawBattle(Graphics g) {
        int fh = font.getHeight(), ph = panelH(), sh = h - ph;
        g.setColor(love ? 0x4A2A5A : 0x1B2A4A); g.fillRect(0, 0, w, sh);
        g.setColor(0x2F5A2F); g.fillRect(0, sh * 55 / 100, w, sh);
        for (int i = 0; i < foes.length; i++) drawFoe(g, i);
        for (int i = 0; i < bt.length; i++) drawHeroB(g, i);
        g.setFont(numFont);
        for (int i = 0; i < MAXF; i++) {
            if (fS[i] == null || fAge[i] > 950) { fS[i] = null; continue; }
            int x = fX[i] - numFont.stringWidth(fS[i]) / 2, y = fY[i] - 20;
            g.setColor(fCol[i]); g.drawString(fS[i], x, y, TL);
        }
        g.setFont(font);
        if (bannerT > 0 && banner.length() > 0) {
            int tw = Math.min(w - 8, font.stringWidth(banner) + 12);
            g.setColor(0x000000); g.fillRect((w - tw) / 2, 4, tw, fh + 4);
            g.setColor(0xFFDD33); drawCenter(g, fit(banner, w - 20), 6);
        }
        drawBattlePanel(g, sh, fh);
        if (bPhase == B_MSG) {
            g.setColor(0x000020); g.fillRect(20, 40, w - 40, h - 110);
            g.setColor(0xCCCCFF); g.drawRect(20, 40, w - 40, h - 110);
            int y = 50, from = 0;
            for (int i = 0; i <= bMsg.length(); i++) {
                if (i == bMsg.length() || bMsg.charAt(i) == '\n') {
                    g.setColor(0xFFFFFF); drawCenter(g, fit(bMsg.substring(from, i), w - 50), y);
                    y += fh + 2; from = i + 1;
                }
            }
        }
    }

    private void drawBattlePanel(Graphics g, int sh, int fh) {
        g.setColor(0x0A0A18); g.fillRect(0, sh, w, h - sh);
        g.setColor(0x8888CC); g.drawLine(0, sh, w, sh);
        int cw = (w - 16) / 2, r1 = sh + 5, r2 = sh + 5 + fh + 4;
        Hero a = bt[clamp(bActor, 0, bt.length - 1)];
        if (bPhase == B_SKILL) {
            for (int i = 0; i < a.skillCount(); i++) {
                int x = 12 + (i % 2) * cw, y = i < 2 ? r1 : r2;
                boolean ok = !bBlock[i] && a.mp >= skillCost(a, i);
                g.setColor(i == bSkSel ? 0xFFDD33 : (ok ? 0xFFFFFF : 0x777777));
                if (i == bSkSel) g.drawString(">", x - 8, y, TL);
                g.drawString(fit(Hero.SKN[a.kind][i] + (bBlock[i] ? " (chờ)" : " " + skillCost(a, i) + "M"), cw - 8), x, y, TL);
            }
            return;
        }
        String[] items = {"Đánh", "Kỹ năng", "Thuốc x" + potions, "Chạy"};
        for (int i = 0; i < 4; i++) {
            int x = 12 + (i % 2) * cw, y = i < 2 ? r1 : r2;
            g.setColor(i == bSel ? 0xFFDD33 : 0xFFFFFF);
            if (i == bSel) g.drawString(">", x - 8, y, TL);
            g.drawString(items[i], x, y, TL);
        }
    }

    private void drawOver(Graphics g) {
        g.setColor(0x000000); g.fillRect(0, 0, w, h);
        g.setFont(big); g.setColor(0xCC3333); drawCenter(g, "ĐỘI ĐÃ GỤC NGÃ", h / 3);
        g.setFont(font); g.setColor(0xFFFFFF); drawCenter(g, "Nhấn OK để tỉnh lại", h / 2);
    }

    private void drawEnd(Graphics g) {
        g.setColor(0x101830); g.fillRect(0, 0, w, h);
        g.setFont(big); g.setColor(0xFFDD33); drawCenter(g, "HẾT", h / 4);
        g.setFont(font); g.setColor(0xFFFFFF); drawCenter(g, "Cảm ơn bạn đã chơi!", h / 2);
    }
}
