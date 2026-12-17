/**
 * Quái vật. Mỗi trận có 1-3 quái (mảng Monster[]).
 * Quái đặc biệt, tướng lĩnh, Yêu Vương có chiêu riêng (skill) và hồi chiêu (skillCd) như nhân vật.
 *
 * rigged = trận "ép thua": quái không thể bị hạ (máu không xuống dưới 70%), cuối cùng đội phải gục.
 * boss: 0 = quái thường gặp ngẫu nhiên, 1-19 = trận cốt truyện (xem group()), 100 = đợt quái trong kịch bản.
 */
public class Monster {
    public static final int SK_NONE = 0, SK_HEAVY = 1, SK_SWEEP = 2, SK_STUN = 3, SK_HEAL = 4;

    public String name, skillName = "";
    public int lv, hp, maxHp, atk, def, exp, gold, color, size;
    public int boss, stun, hits = 1;
    public int skill, skillCd, cdLeft;
    public boolean rigged;

    //                          0 phố, 1 trường, 2 bãi tập, 3 đê, 4 rừng quỷ, 5 hang
    private static final String[][] NAMES = {
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"},
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"},
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"},
        {"Quỷ con", "Yêu nhện", "Dơi quỷ"},
        {"Sói quỷ", "Cương thi", "Ma rừng"},
        {"Quỷ binh", "Ma kiếm", "Quái hang"}
    };
    private static final int[] MIN_LV = {1, 1, 1, 1, 4, 8};
    private static final int[] COLORS = {0x44CC44, 0xCC4444, 0x8844CC};

    private void sk(int type, String n, int cd) {
        skill = type;
        skillName = n;
        skillCd = cd;
    }

    private void stats(int lv) {
        this.lv = lv;
        maxHp = 14 + lv * 8;
        hp = maxHp;
        atk = 3 + lv * 2;
        def = lv;
        exp = 6 + lv * 5;
        size = 26 + Math.min(lv, 10) * 3;
    }

    /** Quái thường theo bản đồ. Rừng Quỷ và Hang có chiêu riêng. */
    public static Monster spawn(int mapId) {
        Monster m = new Monster();
        int idx = U.rnd(3);
        m.name = NAMES[mapId][idx];
        m.color = COLORS[idx];
        m.stats(MIN_LV[mapId] + U.rnd(3));
        m.gold = 2 + U.rnd(m.lv * 2 + 1);
        if (mapId == 4) {
            if (idx == 0) m.sk(SK_HEAVY, "Cắn xé", 2);
            else if (idx == 1) m.sk(SK_STUN, "Thôi miên", 3);
            else m.sk(SK_HEAL, "Hấp thụ", 3);
        } else if (mapId == 5) {
            if (idx == 0) m.sk(SK_HEAVY, "Đâm mạnh", 2);
            else if (idx == 1) m.sk(SK_STUN, "Ám ảnh", 3);
            else m.sk(SK_HEAVY, "Đập đá", 2);
        }
        return m;
    }

    /** Trận ngẫu nhiên: 1-3 quái. */
    public static Monster[] encounter(int mapId) {
        int r = U.rnd(100), n;
        if (mapId == 4) n = r < 50 ? 1 : (r < 90 ? 2 : 3);
        else if (mapId == 5) n = r < 30 ? 1 : (r < 80 ? 2 : 3);
        else n = r < 70 ? 1 : 2;
        Monster[] a = new Monster[n];
        for (int i = 0; i < n; i++) a[i] = spawn(mapId);
        return a;
    }

    /** Đợt quái trong kịch bản: n quái cấp lv, quái cấp cao có chiêu. */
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

    private static Monster thug(int lv, int hp, int atk, int def, int exp) {
        Monster m = new Monster();
        m.name = "Côn đồ";
        m.color = 0x555555;
        m.lv = lv; m.maxHp = hp; m.hp = hp; m.atk = atk; m.def = def; m.exp = exp; m.size = 40;
        return m;
    }

    private static Monster big(String name, int lv, int hp, int atk, int def, int exp, int color, int size) {
        Monster m = new Monster();
        m.name = name; m.lv = lv; m.maxHp = hp; m.hp = hp; m.atk = atk; m.def = def; m.exp = exp;
        m.color = color; m.size = size;
        return m;
    }

    /**
     * Mã trận cốt truyện:
     *  1-4 bốn tướng (Tuấn một mình) | 5 Yêu Vương | 6 Yêu Vương Khổng Lồ | 7 băng côn đồ (cảnh cuối)
     *  8-10 côn đồ (Hoa, mở đầu; 10 ép thua) | 13 bầy quái tràn vào trường (ép thua)
     *  17 Tướng Thiết Giáp ở ải 4 (ép thua) | 19 Yêu Vương áp đảo (ép thua)
     */
    public static Monster[] group(int id) {
        Monster[] a;
        switch (id) {
            case 7:
                a = new Monster[3];
                for (int i = 0; i < 3; i++) a[i] = thug(3, 50, 9, 3, 0);
                break;
            case 8:
                a = new Monster[] {thug(1, 22, 6, 1, 14)};
                break;
            case 9:
                a = new Monster[] {thug(1, 20, 6, 1, 12), thug(1, 20, 6, 1, 12)};
                break;
            case 10: {
                Monster l = big("Thủ lĩnh côn đồ", 5, 80, 14, 4, 0, 0x222222, 48);
                l.rigged = true;
                a = new Monster[] {l, thug(1, 20, 6, 1, 0), thug(1, 20, 6, 1, 0)};
                break;
            }
            case 13:
                a = new Monster[3];
                for (int i = 0; i < 3; i++) {
                    a[i] = big("Quái tràn vào", 6, 90, 18, 5, 0, i == 1 ? 0x8844CC : 0xAA3333, 50);
                    a[i].rigged = true;
                }
                break;
            case 17: {
                Monster m = big("Tướng Thiết Giáp", 13, 300, 36, 12, 0, 0x8899AA, 70);
                m.rigged = true; m.hits = 2; m.sk(SK_HEAVY, "Đập khiên", 2);
                a = new Monster[] {m};
                break;
            }
            case 19: {
                Monster m = big("Yêu Vương", 15, 360, 32, 12, 0, 0x990022, 70);
                m.rigged = true; m.hits = 2; m.sk(SK_HEAVY, "Hắc ám", 3);
                a = new Monster[] {m};
                break;
            }
            default:
                a = new Monster[] {boss(id)};
                break;
        }
        for (int i = 0; i < a.length; i++) a[i].boss = id;
        return a;
    }

    private static Monster boss(int id) {
        Monster m;
        switch (id) {
            case 1: m = big("Tướng Thiết Giáp", 10, 200, 22, 8, 70, 0x8899AA, 60); m.sk(SK_HEAVY, "Đập khiên", 2); break;
            case 2: m = big("Tướng Độc Nhện", 11, 230, 24, 9, 80, 0x44AA55, 62); m.sk(SK_STUN, "Phun tơ độc", 3); break;
            case 3: m = big("Tướng Hỏa Long", 12, 260, 26, 10, 90, 0xDD5522, 66); m.sk(SK_HEAVY, "Hỏa cầu", 3); break;
            case 4: m = big("Tướng Ảnh Ma", 13, 300, 28, 11, 100, 0x6633AA, 66); m.sk(SK_STUN, "Ám ảnh", 3); break;
            case 5: m = big("Yêu Vương", 15, 340, 30, 12, 0, 0x990022, 74); m.sk(SK_HEAVY, "Hắc ám", 3); break;
            default: m = big("Yêu Vương Khổng Lồ", 20, 800, 34, 16, 0, 0x660011, 110); m.sk(SK_HEAVY, "Dậm đất", 3); break;
        }
        return m;
    }
}
