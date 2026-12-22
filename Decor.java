import javax.microedition.lcdui.*;

/** Biển tên và đồ vật đặc trưng của từng map (chỉ để trang trí, đi xuyên được). */
public class Decor {
    // mỗi vật: các bộ {màu, x, y, rộng, cao} tính bằng pixel trong ô 16x16
    private static final int[][] ART = {
        {0x6B4A2B,0,3,30,11, 0xFFFFFF,1,4,28,7, 0xFF8888,10,4,18,7, 0xDDDDFF,2,5,7,5},            // 0 giường
        {0x885533,0,7,32,9, 0xEEEEEE,0,5,32,3, 0x33AA55,3,0,5,5, 0x3388DD,11,1,4,4, 0xDD4444,22,0,6,5}, // 1 quầy thuốc
        {0xF4F4F4,0,3,24,10, 0xF4F4F4,24,6,7,7, 0x66CCFF,24,7,5,3, 0xDD2222,10,4,3,8, 0xDD2222,7,7,9,2, 0x222222,3,12,6,4, 0x222222,22,12,6,4, 0x3399FF,14,1,5,2}, // 2 cứu hộ
        {0x225533,0,0,30,11, 0xFFFFFF,3,3,16,1, 0xFFFFFF,3,6,22,1, 0x885533,4,11,2,5, 0x885533,24,11,2,5}, // 3 bảng
        {0x999AA8,3,3,10,12, 0x999AA8,5,1,6,2, 0x444455,7,4,2,8, 0x444455,5,6,6,2},              // 4 bia mộ
        {0x8B5A2B,2,8,28,5, 0x6B3F1B,6,13,20,2, 0x553311,15,0,2,8, 0xEEEEEE,17,1,9,6},           // 5 thuyền
        {0xDD4444,0,0,32,5, 0xFFFFFF,6,0,6,5, 0xFFFFFF,20,0,6,5, 0x664422,2,5,2,11, 0x664422,28,5,2,11, 0xAA7744,2,9,28,5, 0x44BB44,6,6,6,3, 0xFFAA22,18,6,6,3}, // 6 sạp
        {0x667080,2,2,24,14, 0x333844,5,5,10,6, 0xFF3333,19,5,3,3, 0x33FF66,19,10,3,3, 0x444A55,22,0,3,3}, // 7 máy
        {0x555555,3,5,22,8, 0xFFCC33,6,2,6,4, 0x88DDFF,14,1,6,5, 0x222222,5,12,5,4, 0x222222,18,12,5,4}, // 8 xe goòng
        {0x2244AA,0,6,30,7, 0xEEEEEE,7,2,15,5, 0x66CCFF,9,3,11,3, 0xFF2222,11,0,4,2, 0x3366FF,15,0,4,2, 0x222222,3,12,6,4, 0x222222,21,12,6,4}, // 9 xe cảnh sát
        {0x8B6B45,4,6,9,10, 0xC9A878,3,4,11,3, 0x2E7D32,14,11,3,5},                              // 10 gốc cây
        {0xDD8833,1,1,30,3, 0xDD8833,1,8,30,3, 0x664422,1,0,2,16, 0x664422,29,0,2,16, 0xEE3333,5,4,5,4, 0x33AADD,13,4,5,4, 0xEEDD33,21,4,5,4}, // 11 kệ hàng
        {0xFFFFFF,4,8,9,8, 0xFFFFFF,5,2,7,6, 0x222222,7,4,1,1, 0x222222,10,4,1,1, 0xFF8822,8,6,3,1, 0x333333,4,0,9,2} // 12 người tuyết
    };
    // theo map: các bộ {kiểu, ô x, ô y}
    private static final int[][] MAP = {
        {3,9,3}, {3,12,3, 3,15,3}, {10,8,3, 10,14,5, 3,11,3}, {5,8,1, 5,16,2}, {10,8,5, 10,12,8, 10,18,6},
        {4,12,3, 8,18,4}, {6,18,11, 3,32,11}, {9,6,4, 3,11,3, 9,14,10}, {0,5,3, 0,8,3, 1,12,3, 2,6,11},
        {11,6,3, 11,9,3, 11,12,3, 1,16,3}, {4,6,4, 4,9,4, 4,12,4, 4,8,7}, {10,7,5, 10,13,12, 5,18,8},
        {6,6,3, 6,10,3, 6,14,3}, {7,6,3, 7,10,3, 7,14,12}, {8,6,4, 8,11,12, 8,18,6}, {5,7,3, 5,16,4},
        {12,7,4, 10,11,6, 12,15,14}
    };

    public static int[] spots(int id) {
        return MAP[id];
    }

    public static void draw(Graphics g, int id, String name, int row, int camX, int camY, Font f) {
        int[] m = MAP[id];
        for (int i = 0; i < m.length; i += 3) {
            int[] a = ART[m[i]];
            int ox = m[i + 1] * 16 - camX, oy = m[i + 2] * 16 - camY;
            for (int k = 0; k < a.length; k += 5) {
                g.setColor(a[k]);
                g.fillRect(ox + a[k + 1], oy + a[k + 2], a[k + 3], a[k + 4]);
            }
        }
        int x = 24 - camX, y = (row - 2) * 16 - camY, bw = f.stringWidth(name) + 10;
        g.setColor(0x553311);
        g.fillRect(x + 6, y + 10, 3, 14);
        g.fillRect(x + bw - 9, y + 10, 3, 14);
        g.setColor(0xC89050);
        g.fillRect(x, y - 3, bw, f.getHeight() + 2);
        g.setColor(0x553311);
        g.drawRect(x, y - 3, bw - 1, f.getHeight() + 1);
        g.setColor(0x221100);
        g.drawString(name, x + 5, y - 2, Graphics.TOP | Graphics.LEFT);
    }
}
