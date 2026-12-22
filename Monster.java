/**
 * Quái vật. Mỗi trận có 1-3 quái (mảng Monster[]).
 * Cập nhật: rollLevel mới (20% Lv3, 20% Lv5, 35% Lv Tuấn, 25% Lv Tuấn + 5..8),
 * towerWave (tầng 1 = Lv3, +1/tầng), arenaForHero (+1..3), lairGroup (scale theo Lv Tuấn).
 */
public class Monster {
    public static final int SK_NONE = 0, SK_HEAVY = 1, SK_SWEEP = 2, SK_STUN = 3, SK_HEAL = 4;

    public String name, skillName = "";
    public int lv, hp, maxHp, atk, def, exp, gold, color, size;
    public int boss, stun, hits = 1;
    public int skill, skillCd, cdLeft;
    public int bleedLeft, bleedDmg;
    public boolean rigged;

    private static final String[][] NAMES = {
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"}, {"Quỷ con", "Yêu nhện", "Dơi quỷ"}, {"Quỷ con", "Yêu nhện", "Dơi quỷ"},
        {"Cua quỷ", "Rắn nước", "Dơi quỷ"}, {"Sói quỷ", "Cương thi", "Ma rừng"}, {"Quỷ binh", "Ma kiếm", "Quái hang"},
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"}, {"Tên trộm ma", "Chó quỷ", "Phạm nhân quỷ"}, {"Bệnh nhân quỷ", "Vi khuẩn", "Ma y tá"},
        {"Xe đẩy quỷ", "Ma-nơ-canh", "Chuột cống"}, {"Bộ xương", "Cương thi", "Hồn ma"}, {"Cá sấu quỷ", "Đỉa khổng lồ", "Nấm độc"},
        {"Quỷ buôn", "Heo quỷ", "Gà ma"}, {"Robot hỏng", "Cống quỷ", "Máy ma"}, {"Dơi đá", "Sâu mỏ", "Golem"},
        {"Cua biển", "Sứa độc", "Hải quỷ"}, {"Sói tuyết", "Yeti", "Ma băng"}
    };
    private static final int[] COLORS = {0x44CC44, 0xCC4444, 0x8844CC};
    private static final int[] MAPTINT = {0, 0, 0, 0x2288AA, 0x226633, 0x663366, 0, 0x4466AA, 0xCCCCCC, 0xEE8844, 0x777799,
        0x558833, 0xCC9944, 0x888888, 0x996644, 0x44AACC, 0xAADDFF};

    public static String nameOf(int mapId, int idx) { return NAMES[mapId][idx]; }
    public static int colorOf(int mapId, int idx) { return MAPTINT[mapId] != 0 && idx == 1 ? MAPTINT[mapId] : COLORS[idx]; }

    private void sk(int type, String n, int cd) { skill = type; skillName = n; skillCd = cd; }

    private void stats(int lv) {
        this.lv = lv; maxHp = 30 + 10 * lv; hp = maxHp; atk = 3 + 2 * lv; def = lv; exp = 8 + 4 * lv;
        size = 26 + Math.min(lv, 30);
    }

    /** 20% Lv3, 20% Lv5, 35% Lv Tuấn, 25% Lv Tuấn + (5..8). */
    public static int rollLevel(int tuanLv) {
        int r = U.rnd(100);
        if (r < 20) return 3;
        if (r < 40) return 5;
        if (r < 75) return Math.max(1, tuanLv + U.rnd(3) - 1);
        return Math.max(1, tuanLv + 5 + U.rnd(4));
    }

    public static Monster spawn(int mapId, int lv) {
        Monster m = new Monster();
        int idx = U.rnd(3);
        m.name = NAMES[mapId][idx];
        m.color = MAPTINT[mapId] != 0 && idx == 1 ? MAPTINT[mapId] : COLORS[idx];
        m.stats(lv);
        m.gold = 3 + U.rnd(lv + 3);
        if (lv >= 8) {
            if (idx == 0) m.sk(SK_HEAVY, "Vồ mạnh", 2);
            else if (idx == 1) m.sk(SK_STUN, "Gây choáng", 3);
            else m.sk(SK_HEAL, "Hồi phục", 3);
        }
        return m;
    }

    public static Monster[] encounter(int mapId, int n, int tuanLv) {
        Monster[] a = new Monster[n];
        for (int i = 0; i < n; i++) a[i] = spawn(mapId, rollLevel(tuanLv));
        return a;
    }

    public static Monster[] wave(int lv, int n) {
        Monster[] a = new Monster[n];
        for (int i = 0; i < n; i++) {
            Monster m = new Monster();
            int idx = U.rnd(3);
            m.name = idx == 0 ? "Quỷ lính" : (idx == 1 ? "Yêu nhện" : "Dơi quỷ");
            m.color = COLORS[idx];
            m.boss = 100;
            m.stats(lv);
            if (lv >= 6 && U.rnd(100) < 50) {
                if (idx == 2) m.sk(SK_SWEEP, "Vỗ cánh", 3);
                else if (idx == 1) m.sk(SK_STUN, "Tơ độc", 3);
                else m.sk(SK_HEAVY, "Vồ mạnh", 2);
            }
            a[i] = m;
        }
        return a;
    }

    /** Tháp thử thách: tầng 1 = Lv3, mỗi tầng +1 Lv. */
    public static Monster[] towerWave(int floor) {
        int lv = 2 + Math.max(1, floor);
        int n = 1 + (floor % 3);
        return wave(lv, n);
    }

    private static Monster thug(int lv, int hp, int atk, int def, int exp) {
        Monster m = new Monster();
        m.name = "Côn đồ"; m.color = 0x555555;
        m.lv = lv; m.maxHp = hp; m.hp = hp; m.atk = atk; m.def = def; m.exp = exp; m.size = 40;
        return m;
    }

    private static Monster big(String name, int lv, int hpMul, int atkMul, int exp, int color, int size) {
        Monster m = new Monster();
        m.name = name; m.stats(lv);
        m.maxHp = m.maxHp * hpMul / 10; m.hp = m.maxHp;
        m.atk = m.atk * atkMul / 10; m.exp = exp; m.color = color; m.size = size;
        return m;
    }

    public static Monster[] group(int id) {
        Monster[] a;
        switch (id) {
            case 7:
                a = new Monster[3];
                for (int i = 0; i < 3; i++) a[i] = thug(3, 120, 12, 3, 0);
                break;
            case 8: a = new Monster[] {thug(1, 66, 6, 1, 14)}; break;
            case 9: a = new Monster[] {thug(1, 60, 6, 1, 12), thug(1, 60, 6, 1, 12)}; break;
            case 10: {
                Monster l = big("Thủ lĩnh côn đồ", 5, 25, 10, 0, 0x222222, 48); l.rigged = true;
                a = new Monster[] {l, thug(1, 60, 6, 1, 0), thug(1, 60, 6, 1, 0)};
                break;
            }
            case 13:
                a = new Monster[3];
                for (int i = 0; i < 3; i++) {
                    a[i] = big("Quái tràn vào", 8, 20, 10, 0, i == 1 ? 0x8844CC : 0xAA3333, 50);
                    a[i].rigged = true;
                }
                break;
            case 17: {
                Monster m = big("Tướng Thiết Giáp", 25, 20, 12, 0, 0x8899AA, 70);
                m.rigged = true; m.hits = 2; m.sk(SK_HEAVY, "Đập khiên", 2);
                a = new Monster[] {m};
                break;
            }
            case 19: {
                Monster m = big("Yêu Vương", 25, 20, 12, 0, 0x990022, 70);
                m.rigged = true; m.hits = 2; m.sk(SK_HEAVY, "Hắc ám", 3);
                a = new Monster[] {m};
                break;
            }
            default: a = new Monster[] {boss(id)}; break;
        }
        for (int i = 0; i < a.length; i++) a[i].boss = id;
        return a;
    }

    /** Hang Yêu Vương: quái & tướng bám theo Lv Tuấn, tướng cao/mạnh hơn. */
    public static Monster[] lairGroup(int id, int tuanLv) {
        int baseLv = Math.max(10, tuanLv);
        Monster[] a;
        switch (id) {
            case 17: {
                Monster m = big("Tướng Thiết Giáp", baseLv + 8, 28, 15, 0, 0x8899AA, 70);
                m.rigged = true; m.hits = 2; m.sk(SK_HEAVY, "Đập khiên", 2);
                a = new Monster[] {m};
                break;
            }
            case 1: {
                Monster m = big("Tướng Thiết Giáp", baseLv + 5, 85, 14, 420 + baseLv * 15, 0x8899AA, 60);
                m.sk(SK_HEAVY, "Đập khiên", 2); a = new Monster[] {m}; break;
            }
            case 2: {
                Monster m = big("Tướng Độc Nhện", baseLv + 7, 95, 14, 480 + baseLv * 16, 0x44AA55, 62);
                m.sk(SK_STUN, "Phun tơ độc", 3); a = new Monster[] {m}; break;
            }
            case 3: {
                Monster m = big("Tướng Hỏa Long", baseLv + 9, 105, 15, 540 + baseLv * 18, 0xDD5522, 66);
                m.sk(SK_HEAVY, "Hỏa cầu", 3); a = new Monster[] {m}; break;
            }
            case 4: {
                Monster m = big("Tướng Ảnh Ma", baseLv + 11, 115, 16, 620 + baseLv * 20, 0x6633AA, 66);
                m.sk(SK_STUN, "Ám ảnh", 3); a = new Monster[] {m}; break;
            }
            case 5: {
                Monster m = big("Yêu Vương", baseLv + 13, 145, 16, 0, 0x990022, 74);
                m.sk(SK_HEAVY, "Hắc ám", 3); a = new Monster[] {m}; break;
            }
            case 6: {
                Monster m = big("Yêu Vương Khổng Lồ", baseLv + 16, 200, 17, 0, 0x660011, 110);
                m.sk(SK_HEAVY, "Dậm đất", 3); a = new Monster[] {m}; break;
            }
            default: return group(id);
        }
        for (int i = 0; i < a.length; i++) a[i].boss = id;
        return a;
    }

    private static Monster boss(int id) {
        Monster m;
        switch (id) {
            case 1: m = big("Tướng Thiết Giáp", 48, 85, 12, 400, 0x8899AA, 60); m.sk(SK_HEAVY, "Đập khiên", 2); break;
            case 2: m = big("Tướng Độc Nhện", 50, 95, 12, 450, 0x44AA55, 62); m.sk(SK_STUN, "Phun tơ độc", 3); break;
            case 3: m = big("Tướng Hỏa Long", 52, 100, 12, 500, 0xDD5522, 66); m.sk(SK_HEAVY, "Hỏa cầu", 3); break;
            case 4: m = big("Tướng Ảnh Ma", 54, 110, 13, 600, 0x6633AA, 66); m.sk(SK_STUN, "Ám ảnh", 3); break;
            case 5: m = big("Yêu Vương", 56, 140, 13, 0, 0x990022, 74); m.sk(SK_HEAVY, "Hắc ám", 3); break;
            default: m = big("Yêu Vương Khổng Lồ", 60, 200, 14, 0, 0x660011, 110); m.sk(SK_HEAVY, "Dậm đất", 3); break;
        }
        return m;
    }

    /** Đấu trường: Lv nhân vật được chọn + 1..3. */
    public static Monster[] arenaForHero(int heroLv, int round) {
        int lv = Math.max(1, heroLv + 1 + U.rnd(3));
        Monster m = big(round % 2 == 0 ? "Tướng đấu trường" : "Võ sĩ quỷ", lv, 38, 11, 120 + lv * 12,
                round % 2 == 0 ? 0xAA5522 : 0x5577AA, 62);
        m.sk(SK_HEAVY, "Đòn mạnh", 3);
        m.boss = 101;
        return new Monster[] {m};
    }

    public static Monster[] arena(int tuanLv, int round) {
        return arenaForHero(tuanLv, round);
    }
}
