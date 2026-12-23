import javax.microedition.lcdui.*;

/** Màn hình tiêu đề kiểu anime: hai thế giới song song, Tuấn và Hoa. */
public class Title {
    // màu: 0 tóc, 1 tóc tối, 2 tóc sáng, 3 da, 4 da tối, 5 nét, 6 trắng, 7 áo, 8 áo tối, 9 mắt, 10 đỏ
    private static Image tuan, hoa;

    // khuôn mặt chung (khung 96x128): {kiểu 0=elip 1=tam giác 2=chữ nhật, màu, ...}
    private static final int[][] FACE = {
        {2,4, 41,78,14,16}, {0,3, 48,56,25,27}, {1,3, 25,62,71,62,48,90}, {0,3, 23,60,4,7}, {0,3, 73,60,4,7},
        // mắt anime to
        {0,6, 36,62,8,8}, {0,6, 60,62,8,8}, {0,9, 37,63,5,7}, {0,9, 59,63,5,7}, {0,5, 37,64,3,4}, {0,5, 59,64,3,4},
        {0,6, 35,60,2,2}, {0,6, 57,60,2,2}, {0,6, 39,67,1,1}, {0,6, 61,67,1,1},
        {1,5, 27,56,45,53,45,56}, {1,5, 69,56,51,53,51,56}, {1,1, 28,50,43,47,43,49}, {1,1, 68,50,53,47,53,49},
        {2,4, 47,72,2,3}, {1,10, 43,79,53,79,48,83}
    };
    private static final int[][] TUAN_BACK = {{0,1, 48,46,34,34}};
    private static final int[][] TUAN_BODY = {
        {0,7, 48,128,42,36}, {1,6, 34,94,48,94,42,112}, {1,6, 62,94,48,94,54,112}, {1,8, 45,96,51,96,48,128},
        {1,8, 12,128,26,104,28,128}, {1,8, 84,128,70,104,68,128}
    };
    private static final int[][] TUAN_HAIR = {
        {0,0, 48,34,30,20}, {1,0, 20,30,44,32,24,58}, {1,0, 30,28,56,30,40,54}, {1,0, 44,26,70,32,56,50},
        {1,0, 60,28,76,34,72,60}, {1,0, 22,26,34,8,44,24}, {1,0, 40,20,58,2,62,22}, {1,0, 56,20,82,14,70,34},
        {1,0, 18,36,8,28,28,28}, {1,2, 36,24,54,18,44,34}
    };
    private static final int[][] HOA_BACK = {
        {0,1, 48,52,35,38}, {1,1, 13,52,6,126,36,100}, {1,1, 83,52,90,126,60,100}
    };
    private static final int[][] HOA_BODY = {
        {0,7, 48,128,34,35}, {1,8, 30,96,48,110,28,108}, {1,8, 66,96,48,110,68,108},
        {1,10, 48,106,36,100,38,114}, {1,10, 48,106,60,100,58,114}, {1,10, 46,108,50,108,42,126},
        {1,10, 46,108,50,108,54,126}, {0,10, 48,107,4,4}
    };
    private static final int[][] HOA_HAIR = {
        {0,0, 48,34,30,20}, {1,0, 20,32,48,28,28,56}, {1,0, 34,26,62,28,46,52}, {1,0, 52,26,76,32,66,56},
        {1,0, 18,36,28,40,17,102}, {1,0, 78,36,68,40,79,102}, {1,2, 36,22,58,18,44,30},
        {1,10, 66,22,80,12,78,28}, {1,10, 66,22,58,10,72,12}, {0,10, 68,21,3,3}
    };

    private static Image make(int[][][] parts, int[] pal, int w, int h) {
        int n = 0;
        for (int i = 0; i < parts.length; i++) n += parts[i].length;
        int[][] all = new int[n][];
        for (int i = 0, k = 0; i < parts.length; i++) {
            System.arraycopy(parts[i], 0, all, k, parts[i].length);
            k += parts[i].length;
        }
        int[] px = Sprites.sharp(MonsterArt.raster(all, pal, w, h, 96, 128), w, h);
        return Image.createRGBImage(px, w, h, true);
    }

    public static void draw(Graphics g, int w, int h, int tick) {
        for (int i = 0; i < 24; i++) { // trời hoàng hôn tím - hồng - cam
            int r = 20 + i * 10, gr = 14 + i * 5, b = 62 + i * 3;
            g.setColor((r << 16) | (gr << 8) | b);
            g.fillRect(0, h * i / 24, w, h / 24 + 1);
        }
        g.setColor(0xFFFFFF);
        for (int i = 0; i < 30; i++) g.fillRect((i * 67 + 13) % w, (i * 29 + 7) % (h / 2), 1 + i % 7 / 6, 1);
        g.setColor(0xFFE9B0);
        g.fillArc(w / 2 - 55, h / 4, 110, 110, 0, 360);
        g.setColor(0xFFF6D8);
        g.fillArc(w / 2 - 42, h / 4 + 13, 84, 84, 0, 360);
        for (int i = 0; i * 18 < w; i++) { // thành phố và bóng ngược của thế giới bên kia
            int bh = 18 + (i * 37) % 34;
            g.setColor(0x24143C);
            g.fillRect(i * 18, h - bh, 16, bh);
            g.setColor(0x3A2466);
            g.fillRect(i * 18 + 4, 0, 12, bh / 3);
            g.setColor(0xFFD866);
            for (int y = h - bh + 4; y < h - 3; y += 8) g.fillRect(i * 18 + 3 + (y & 8) / 2, y, 3, 3);
        }
        if (tuan == null) {
            int ih = h * 72 / 100, iw = ih * 3 / 4;
            tuan = make(new int[][][] {TUAN_BACK, TUAN_BODY, FACE, TUAN_HAIR},
                    new int[] {0x3A2A22, 0x221812, 0x7A5A44, 0xFFDCB8, 0xE0A888, 0x1A1018, 0xFFFFFF, 0x2F6FD0, 0x1F4688, 0x6A4020, 0xC85060}, iw, ih);
            hoa = make(new int[][][] {HOA_BACK, HOA_BODY, FACE, HOA_HAIR},
                    new int[] {0x3A2030, 0x241420, 0x8A5068, 0xFFE2C4, 0xEAB095, 0x1A1018, 0xFFFFFF, 0xF4F4FA, 0x2A3A7A, 0x8A3A50, 0xE04060}, iw, ih);
        }
        g.drawImage(tuan, -8, h - tuan.getHeight(), Graphics.TOP | Graphics.LEFT);
        g.drawImage(hoa, w - hoa.getWidth() + 8, h - hoa.getHeight(), Graphics.TOP | Graphics.LEFT);
        g.setColor(0xFFB7D0);
        for (int i = 0; i < 16; i++) { // cánh hoa rơi
            int x = (i * 53 + tick / (40 + i % 3 * 15)) % w, y = (i * 41 + tick / (25 + i % 4 * 8)) % h;
            g.fillArc(x, y, 5, 3, 0, 360);
        }
    }
}
