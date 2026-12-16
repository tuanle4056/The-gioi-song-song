/**
 * Quái vật. Quái thường sinh theo bản đồ (chỉ số mảng = id bản đồ), boss theo cốt truyện.
 * Muốn cân bằng game: chỉnh số trong spawn() và boss() bên dưới.
 */
public class Monster {
    public String name;
    public int lv, hp, maxHp, atk, def, exp, gold, color, size;
    public int boss;  // 0 = quái thường, 1-4 = tướng, 5 = Yêu Vương, 6 = Yêu Vương Khổng Lồ, 7 = côn đồ
    public int stun;  // số lượt bị choáng còn lại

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

    public static Monster spawn(int mapId) {
        Monster m = new Monster();
        int idx = U.rnd(3);
        m.name = NAMES[mapId][idx];
        m.color = COLORS[idx];
        m.lv = MIN_LV[mapId] + U.rnd(3);
        m.maxHp = 14 + m.lv * 8;
        m.hp = m.maxHp;
        m.atk = 3 + m.lv * 2;
        m.def = m.lv;
        m.exp = 6 + m.lv * 5;
        m.gold = 2 + U.rnd(m.lv * 2 + 1);
        m.size = 26 + Math.min(m.lv, 10) * 3;
        return m;
    }

    public static Monster boss(int id) {
        Monster m = new Monster();
        m.boss = id;
        switch (id) {
            case 1: m.set("Tướng Thiết Giáp", 10, 200, 22, 8, 70, 0x8899AA, 46); break;
            case 2: m.set("Tướng Độc Nhện", 11, 230, 24, 9, 80, 0x44AA55, 48); break;
            case 3: m.set("Tướng Hỏa Long", 12, 260, 26, 10, 90, 0xDD5522, 52); break;
            case 4: m.set("Tướng Ảnh Ma", 13, 300, 28, 11, 100, 0x6633AA, 52); break;
            case 5: m.set("Yêu Vương", 15, 360, 32, 12, 0, 0x990022, 60); break;
            case 6: m.set("Yêu Vương Khổng Lồ", 20, 900, 44, 16, 0, 0x660011, 100); break;
            default: m.set("Băng côn đồ", 3, 90, 9, 3, 0, 0x555555, 42); break;
        }
        return m;
    }

    private void set(String name, int lv, int hp, int atk, int def, int exp, int color, int size) {
        this.name = name;
        this.lv = lv;
        this.hp = this.maxHp = hp;
        this.atk = atk;
        this.def = def;
        this.exp = exp;
        this.color = color;
        this.size = size;
        this.gold = 0;
    }
}
