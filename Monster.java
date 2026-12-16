/**
 * Quái vật. Quái thường sinh theo bản đồ (chỉ số mảng = id bản đồ), còn lại là các trận theo cốt truyện.
 * Muốn cân bằng game: chỉnh số trong spawn() và boss() bên dưới.
 *
 * rigged = trận "ép thua": quái không thể bị hạ (máu không xuống dưới 70%), cuối cùng đội phải gục.
 * hits   = số đòn quái đánh mỗi lượt.
 */
public class Monster {
    public String name;
    public int lv, hp, maxHp, atk, def, exp, gold, color, size;
    public int boss;      // 0 = quái thường, còn lại là mã trận cốt truyện (xem boss())
    public int stun;      // số lượt bị choáng còn lại
    public int hits = 1;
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

    /**
     * Mã trận:
     *  1-4 bốn tướng (Tuấn đánh một mình) | 5 Yêu Vương | 6 Yêu Vương Khổng Lồ | 7 côn đồ (cảnh cuối)
     *  8-10 côn đồ (Hoa, mở đầu; 10 ép thua) | 11-13 quái tấn công trường (13 ép thua)
     *  14-16 quỷ canh ải 1-3 | 17-18 tướng đánh bại đội ở ải 4 (ép thua)
     */
    public static Monster boss(int id) {
        Monster m = new Monster();
        m.boss = id;
        switch (id) {
            case 1: m.set("Tướng Thiết Giáp", 10, 200, 22, 8, 70, 0x8899AA, 46); break;
            case 2: m.set("Tướng Độc Nhện", 11, 230, 24, 9, 80, 0x44AA55, 48); break;
            case 3: m.set("Tướng Hỏa Long", 12, 260, 26, 10, 90, 0xDD5522, 52); break;
            case 4: m.set("Tướng Ảnh Ma", 13, 300, 28, 11, 100, 0x6633AA, 52); break;
            case 5: m.set("Yêu Vương", 15, 360, 32, 12, 0, 0x990022, 60); break;
            case 6: m.set("Yêu Vương Khổng Lồ", 20, 850, 36, 16, 0, 0x660011, 100); break;
            case 7: m.set("Băng côn đồ", 3, 90, 9, 3, 0, 0x555555, 42); break;

            case 8: m.set("Côn đồ", 1, 24, 7, 1, 16, 0x555555, 40); break;
            case 9: m.set("Côn đồ đầu gấu", 2, 32, 9, 2, 20, 0x663333, 42); break;
            case 10: m.set("Thủ lĩnh côn đồ", 5, 80, 14, 4, 0, 0x222222, 48); m.rigged = true; break;

            case 11: m.set("Quỷ xâm nhập", 4, 70, 14, 4, 25, 0xCC4444, 46); break;
            case 12: m.set("Bầy yêu nhện", 5, 110, 20, 5, 30, 0x8844CC, 50); break;
            case 13: m.set("Bầy quái tràn vào", 8, 220, 24, 6, 0, 0x440044, 80); m.rigged = true; m.hits = 3; break;

            case 14: m.set("Quỷ canh Ải 1", 6, 120, 18, 6, 40, 0xAA5522, 48); break;
            case 15: m.set("Quỷ canh Ải 2", 7, 150, 21, 7, 50, 0x7722AA, 52); break;
            case 16: m.set("Quỷ canh Ải 3", 8, 190, 24, 8, 60, 0xAA2255, 56); m.hits = 2; break;

            case 17: m.set("Tướng Thiết Giáp", 13, 300, 36, 12, 0, 0x8899AA, 60); m.rigged = true; m.hits = 2; break;
            default: m.set("Tướng Hỏa Long", 14, 340, 40, 13, 0, 0xDD5522, 64); m.rigged = true; m.hits = 2; break;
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
