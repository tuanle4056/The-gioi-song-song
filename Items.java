public class Items {
    public static final int N = 22;
    public static final String[] NAME = {"",
        "Thước kẻ", "Quyển sách", "Cặp sách", "Chổi", "Tông lào", "Roi mây", "Gậy", "Dao", "Kiếm", "Súng", "Găng tay vô cực",
        "Áo ba lỗ", "Sơ mi", "Đồng phục", "Váy nữ", "Đồ y tá", "Áo vest", "Cảnh phục", "Khiên", "Áo choàng", "Giáp Iron Man"};
    public static final int[] TYPE = {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2};
    public static final int[] ATK  = {0, 4, 8, 13, 18, 24, 32, 40, 52, 70, 100, 180, 0, 0, 0, 0, 0, 0, 0, 0, 0, 30};
    public static final int[] HP   = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 400, 30, 0, 60, 20, 120, 0, 80, 0, 300, 700};
    public static final int[] DEF  = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 40, 0, 3, 0, 6, 0, 10, 14, 22, 12, 45};
    // Tăng yêu cầu cấp trang bị
    public static final int[] REQ  = {0, 3, 6, 10, 14, 18, 22, 26, 30, 36, 44, 55, 3, 5, 8, 11, 15, 19, 24, 32, 40, 55};
    public static final int[] PRICE = {0, 30, 80, 160, 300, 450, 700, 1000, 1500, 0, 0, 0, 25, 60, 110, 170, 260, 420, 700, 0, 0, 0};
    public static final int[] FRAG = {0, 0, 0, 0, 0, 0, 0, 0, 0, 8, 10, 15, 0, 0, 0, 0, 0, 0, 0, 8, 10, 15};
    public static final int[] FEE  = {0, 0, 0, 0, 0, 0, 0, 0, 0, 800, 2000, 6000, 0, 0, 0, 0, 0, 0, 0, 1500, 2500, 7000};
    public static final int[] CRAFT = {9, 10, 11, 19, 20, 21};

    public static String info(int id) {
        String s = NAME[id] + (TYPE[id] == 1 ? " (vũ khí)" : " (áo)") + ":";
        if (ATK[id] > 0) s += " ATK +" + ATK[id];
        if (HP[id] > 0) s += " HP +" + HP[id];
        if (DEF[id] > 0) s += " DEF +" + DEF[id];
        s += ". Cần Lv" + REQ[id] + ".";
        if (FRAG[id] > 0) s += " Rèn: " + FRAG[id] + " mảnh + " + FEE[id] + "g.";
        else if (PRICE[id] > 0) s += " Giá " + PRICE[id] + "g.";
        return s;
    }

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
