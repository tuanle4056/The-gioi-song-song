/**
 * Danh mục trang bị. id 1-11 vũ khí, 12-21 áo/giáp.
 * Đồ mạnh (FRAG > 0) không bán ở cửa hàng: phải gom đủ mảnh ghép rồi nhờ Thợ rèn ghép (tốn thêm vàng).
 * Mọi món đều có yêu cầu cấp (REQ) mới mặc được.
 */
public class Items {
    public static final int N = 22;
    public static final String[] NAME = {"",
        "Thước kẻ", "Quyển sách", "Cặp sách", "Chổi", "Tông lào", "Roi mây", "Gậy", "Dao", "Kiếm", "Súng", "Găng tay vô cực",
        "Áo ba lỗ", "Sơ mi", "Đồng phục", "Váy nữ", "Đồ y tá", "Áo vest", "Cảnh phục", "Khiên", "Áo choàng", "Giáp Iron Man"};
    public static final int[] TYPE = {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2};
    public static final int[] ATK  = {0, 4, 8, 13, 18, 24, 32, 40, 52, 70, 100, 180, 0, 0, 0, 0, 0, 0, 0, 0, 0, 30};
    public static final int[] HP   = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 400, 30, 0, 60, 20, 120, 0, 80, 0, 300, 700};
    public static final int[] DEF  = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 40, 0, 3, 0, 6, 0, 10, 14, 22, 12, 45};
    public static final int[] REQ  = {0, 1, 5, 9, 13, 17, 22, 27, 32, 38, 45, 45, 1, 3, 6, 10, 14, 19, 25, 32, 40, 45};
    public static final int[] PRICE = {0, 60, 160, 320, 600, 900, 1400, 2000, 3000, 0, 0, 0, 50, 120, 220, 340, 520, 840, 1400, 0, 0, 0};
    public static final int[] FRAG = {0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 10, 15, 0, 0, 0, 0, 0, 0, 0, 8, 10, 15};
    public static final int[] FEE  = {0, 0, 0, 0, 0, 0, 0, 0, 0, 800, 2000, 6000, 0, 0, 0, 0, 0, 0, 0, 1500, 2500, 7000};
    public static final int[] CRAFT = {9, 10, 11, 19, 20, 21};

    public static String info(int id) {
        String s = NAME[id] + (TYPE[id] == 1 ? " (vũ khí)" : " (áo)") + ":";
        if (ATK[id] > 0) s += " ATK +" + ATK[id];
        if (HP[id] > 0) s += " HP +" + HP[id];
        if (DEF[id] > 0) s += " DEF +" + DEF[id];
        s += ". Cần Lv" + REQ[id] + ".";
        if (FRAG[id] > 0) s += " Rèn: " + FRAG[id] + " mảnh + " + FEE[id] + "g (Thợ rèn).";
        else if (PRICE[id] > 0) s += " Giá " + PRICE[id] + "g.";
        return s;
    }

    /** Mảnh rơi từ quái: chọn ngẫu nhiên một món rèn có yêu cầu cấp gần với cấp hiện tại. */
    public static int dropFrag(int lv) {
        int n = 0;
        for (int i = 0; i < CRAFT.length; i++) if (REQ[CRAFT[i]] <= lv + 10) n++;
        if (n == 0) return 0;
        int k = U.rnd(n);
        for (int i = 0; i < CRAFT.length; i++) {
            if (REQ[CRAFT[i]] <= lv + 10) {
                if (k == 0) return CRAFT[i];
                k--;
            }
        }
        return 0;
    }
}
