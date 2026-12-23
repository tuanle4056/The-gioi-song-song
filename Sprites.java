import java.util.Hashtable;
import javax.microedition.lcdui.Image;

/**
 * Toàn bộ HÌNH ẢNH nhân vật và quái vật (pixel art vẽ bằng dữ liệu chữ, KHÔNG cần file ảnh).
 * File này sinh từ công cụ vẽ; muốn đổi hình chỉ cần sửa file này (các file khác không phụ thuộc cách vẽ).
 *
 * Người (p): 0 Tuấn, 1 Hoa, 2 GVCN, 3 Hiệu trưởng, 4 Bạn học, 5 Cảnh sát, 6 côn đồ, 7 trưởng thôn, 8 thợ rèn, 9 y tá, 10 dân làng.
 * Hướng (dir): 0 lên, 1 xuống, 2 trái, 3 phải. Khung (frame): 0 đứng, 1-2 bước.
 * Quái: 9 kiểu (quỷ con, nhện, dơi, sói, cương thi, ma, ác quỷ, người đá, rồng), tô màu theo màu của quái.
 * Ảnh tạo lười (khi cần) và nhớ lại; nếu thiếu bộ nhớ thì trả về null để game vẽ hình dự phòng.
 */
public class Sprites {
    private static final int[][] PAL = {
        {0x3A2A1A, 0x6A5038, 0xF2C9A0, 0xC9856A, 0x101018, 0xFFFFFF, 0x2F6FD0, 0x244F9A, 0x2E3350, 0x222222, 0xF0F0F0, 0xFFD23F},
        {0x2A1A1A, 0x5A3A3A, 0xF6D2B0, 0xD9917A, 0x101018, 0xFFFFFF, 0xF4F4F4, 0xC8C8D0, 0x2A3A7A, 0x5A3A2A, 0xE04060, 0xFFD23F},
        {0x6A6A6A, 0x9A9A9A, 0xF0C49A, 0xC98A66, 0x101018, 0xFFFFFF, 0x3F9F6A, 0x2E7A50, 0x2A3A3A, 0x222222, 0x202020, 0xFFD23F},
        {0xE8E8E8, 0xFFFFFF, 0xEDBE94, 0xC48A64, 0x101018, 0xFFFFFF, 0x7A4A9A, 0x5A3478, 0x3A2A4A, 0x222222, 0x202020, 0xFFD23F},
        {0x8A5A2A, 0xB07A3C, 0xF2C9A0, 0xC9856A, 0x101018, 0xFFFFFF, 0xF0A030, 0xC07A18, 0x3A4A6A, 0xEEEEEE, 0xFFFFFF, 0xFFD23F},
        {0x1A1A1A, 0x3A3A3A, 0xEBBE94, 0xC08560, 0x101018, 0xFFFFFF, 0x5A8AD8, 0x3A62B0, 0x1F2F6A, 0x111111, 0x1F3A7A, 0xFFD23F},
        {0xB02020, 0xE04040, 0xE0AE84, 0xB07A58, 0x101018, 0xFFFFFF, 0x383838, 0x202020, 0x55556A, 0x151515, 0xAA2222, 0xFFD23F},
        {0xEEEEEE, 0xFFFFFF, 0xE8B890, 0xC08560, 0x101018, 0xFFFFFF, 0xAA7722, 0x886618, 0x554422, 0x332211, 0xFFD23F, 0xFFD23F},
        {0x222222, 0x444444, 0xD8A070, 0xA87048, 0x101018, 0xFFFFFF, 0x808080, 0x606060, 0x5A4A3A, 0x222222, 0xE08030, 0xFFD23F},
        {0x5A3A2A, 0x7A5A4A, 0xF6D2B0, 0xD9917A, 0x101018, 0xFFFFFF, 0xF8F8F8, 0xD0D0D8, 0xF0A8B8, 0xFFFFFF, 0xFFFFFF, 0xDD3333},
        {0x553311, 0x775533, 0xE8B890, 0xC08560, 0x101018, 0xFFFFFF, 0x66AA66, 0x488848, 0x7A6A4A, 0x443322, 0xEEDD88, 0xFFD23F}
    };
    private static final int[] STYLE = {0, 1, 0, 3, 0, 2, 0, 3, 0, 2, 0};
    private static final int[] LEGS = {0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0};
    private static Image[][][] cache = new Image[11][4][3];
    private static Hashtable table = new Hashtable();

    /** Người vẽ bằng hình khối trong khung 48x72, nét ở mọi cỡ. */
    private static int[] personPx(int p, int dir, int frame, int w, int h) {
        int[] c = PAL[p];
        int[] pal = {c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8], c[9], c[10], c[11]};
        int st = STYLE[p], a = frame == 1 ? 3 : 0, b = frame == 2 ? 3 : 0;
        boolean side = dir >= 2, front = dir == 1;
        java.util.Vector v = new java.util.Vector();
        if (st == 1) v.addElement(new int[] {0, 0, 24, 28, 17, 22});                 // tóc dài
        // chân, giày
        v.addElement(new int[] {2, 8, side ? 17 : 14, 52, 9, 15 - a});
        v.addElement(new int[] {2, 8, 25, 52, 9, 15 - b});
        v.addElement(new int[] {0, 9, side ? 19 : 18, 67 - a, 7, 4});
        v.addElement(new int[] {0, 9, side ? 26 : 30, 67 - b, 7, 4});
        // thân, tay
        v.addElement(new int[] {0, 6, 24, 45, side ? 10 : 14, 13});
        v.addElement(new int[] {2, 6, side ? 15 : 11, 45, side ? 18 : 26, 10});
        v.addElement(new int[] {2, 7, side ? 15 : 13, 54, side ? 18 : 22, 3});
        if (side) {
            v.addElement(new int[] {0, 7, 27, 45, 4, 10});
            v.addElement(new int[] {0, 2, 27, 55, 3, 3});
        } else {
            v.addElement(new int[] {0, 7, 9, 45, 4, 10});
            v.addElement(new int[] {0, 7, 39, 45, 4, 10});
            v.addElement(new int[] {0, 2, 9, 55, 3, 3});
            v.addElement(new int[] {0, 2, 39, 55, 3, 3});
        }
        if (front) {
            v.addElement(new int[] {1, 5, 18, 34, 30, 34, 24, 43});
            v.addElement(new int[] {1, 10, 22, 38, 26, 38, 24, 52});
        }
        // đầu, tóc
        v.addElement(new int[] {0, 2, 24, 22, 15, 15});
        if (dir == 0) v.addElement(new int[] {0, 0, 24, 21, 16, 16});
        else {
            v.addElement(new int[] {0, 0, side ? 27 : 24, 12, 16, 9});
            v.addElement(new int[] {0, 0, side ? 35 : 10, 20, side ? 7 : 4, side ? 13 : 9});
            if (!side) v.addElement(new int[] {0, 0, 38, 20, 4, 9});
            v.addElement(new int[] {0, 1, 19, 8, 6, 3});
            int ex = side ? 13 : 16;
            v.addElement(new int[] {0, 5, ex, 25, 3, 4});
            v.addElement(new int[] {0, 4, ex, 26, 2, 3});
            v.addElement(new int[] {2, 5, ex - 1, 24, 1, 1});
            if (front) {
                v.addElement(new int[] {0, 5, 32, 25, 3, 4});
                v.addElement(new int[] {0, 4, 32, 26, 2, 3});
            }
            v.addElement(new int[] {2, 3, side ? 12 : 21, 32, 6, 2});
        }
        if (st == 2) {                                                             // mũ
            v.addElement(new int[] {0, 10, 24, 9, 15, 8});
            v.addElement(new int[] {2, 10, side ? 5 : 9, 13, 30, 4});
            v.addElement(new int[] {0, 11, side ? 16 : 24, 9, 3, 3});
        }
        if (st == 3 && dir != 0) v.addElement(new int[] {1, 1, side ? 11 : 17, 33, side ? 22 : 31, 33, side ? 15 : 24, 43}); // râu
        int[][] sh = new int[v.size()][];
        v.copyInto(sh);
        int[] px = MonsterArt.raster(sh, pal, w, h, 72);
        if (dir == 3) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w / 2; x++) {
                    int i = y * w + x, j = y * w + w - 1 - x, t = px[i];
                    px[i] = px[j];
                    px[j] = t;
                }
            }
        }
        return px;
    }

    private static int[] scale(int[] src, int sw, int sh, int dw, int dh) {
        if (sw == dw && sh == dh) return src;
        int[] d = new int[dw * dh];
        for (int y = 0; y < dh; y++) {
            int sy = y * sh / dh;
            for (int x = 0; x < dw; x++) d[y * dw + x] = src[sy * sw + x * sw / dw];
        }
        return d;
    }

    /** Viền tối 1px và viền sáng phía trên để hình nổi, rõ nét. */
    private static int[] sharp(int[] p, int w, int h) {
        int[] o = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            int x = i % w, y = i / w;
            boolean up = y > 0 && (p[i - w] >>> 24) != 0;
            if ((p[i] >>> 24) != 0) o[i] = up ? p[i] : 0xFF000000 | mul(p[i] & 0xFFFFFF, 135);
            else if (up || (y < h - 1 && (p[i + w] >>> 24) != 0) || (x > 0 && (p[i - 1] >>> 24) != 0)
                    || (x < w - 1 && (p[i + 1] >>> 24) != 0)) o[i] = 0xFF101018;
        }
        return o;
    }

    private static int[] gray(int[] src) {
        int[] d = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            int c = src[i];
            if ((c >>> 24) == 0) continue;
            int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
            int l = (r * 3 + g * 5 + b * 2) / 10 * 6 / 10 + 40;
            d[i] = 0xFF000000 | (l << 16) | (l << 8) | l;
        }
        return d;
    }

    /** Người ở kích thước gốc 16x24. */
    public static Image person(int p, int dir, int frame) {
        try {
            if (cache[p][dir][frame] == null) cache[p][dir][frame] = Image.createRGBImage(sharp(personPx(p, dir, frame, 22, 33), 22, 33), 22, 33, true);
            return cache[p][dir][frame];
        } catch (Throwable e) {
            return null;
        }
    }

    /** Người đứng quay mặt sang trái, phóng to tới w x h (dùng trong trận đánh, màn hình tiêu đề). Gray = đã gục. */
    public static Image personBig(int p, int w, int h, boolean gr) {
        String key = "p" + p + "_" + w + "_" + h + (gr ? "g" : "");
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                int[] px = personPx(p, 1, 0, w, h);
                px = sharp(px, w, h);
                if (gr) px = gray(px);
                im = Image.createRGBImage(px, w, h, true);
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }

    /** Người quay mặt sang trái (đứng trong trận đánh). */
    public static Image personFight(int p, int w, int h, boolean gr) {
        int face = p == 6 ? 3 : 2; // côn đồ đứng bên trái nên quay sang phải
        String key = "f" + p + "_" + w + "_" + h + (gr ? "g" : "");
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                int[] px = personPx(p, face, 0, w, h);
                px = sharp(px, w, h);
                if (gr) px = gray(px);
                im = Image.createRGBImage(px, w, h, true);
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }

    // ------------------------------------------------------------ quái

    /** Chọn kiểu hình theo tên quái. */
    public static int artFor(String n) {
        if (has(n, "Thiết Giáp")) return 7;
        if (has(n, "Độc Nhện")) return 1;
        if (has(n, "Hỏa Long")) return 8;
        if (has(n, "Ảnh Ma")) return 5;
        if (has(n, "Yêu Vương")) return 6;
        if (has(n, "nhện") || has(n, "Sâu") || has(n, "Đỉa") || has(n, "Vi khuẩn") || has(n, "Sứa") || has(n, "Cua")) return 1;
        if (has(n, "Dơi")) return 2;
        if (has(n, "Sói") || has(n, "Chó") || has(n, "Heo") || has(n, "Yeti") || has(n, "Gà")) return 3;
        if (has(n, "Cương thi")) return 4;
        if (has(n, "Ma") || has(n, "Hồn") || has(n, "xương") || has(n, "Phạm nhân")) return 5;
        if (has(n, "Golem") || has(n, "Robot") || has(n, "Máy") || has(n, "Xe đẩy") || has(n, "Cống") || has(n, "Nấm")
                || has(n, "Cá sấu") || has(n, "Quái hang")) return 7;
        if (has(n, "Quái") || has(n, "Quỷ binh") || has(n, "Quỷ buôn") || has(n, "Tên trộm") || has(n, "Bệnh nhân")
                || has(n, "Võ sĩ") || has(n, "Tướng")) return 6;
        return 0;
    }

    /** Quái là người (côn đồ) thì trả về mã người, ngược lại -1. */
    public static int humanFor(String n) {
        if (has(n, "Côn đồ") || has(n, "côn đồ")) return 6;
        return -1;
    }

    private static boolean has(String s, String k) {
        return s.indexOf(k) >= 0;
    }

    private static int mul(int c, int k) {
        int r = Math.min(255, ((c >> 16) & 255) * k / 100);
        int g = Math.min(255, ((c >> 8) & 255) * k / 100);
        int b = Math.min(255, (c & 255) * k / 100);
        return (r << 16) | (g << 8) | b;
    }

    /** Hình quái cỡ size x size, tô theo màu col. */
    public static Image monster(String name, int col, int size) {
        String key = "m" + artFor(name) + "_" + col + "_" + size;
        try {
            Image im = (Image) table.get(key);
            if (im == null) {
                int[] px = MonsterArt.render(artFor(name), col, size);
                im = Image.createRGBImage(sharp(px, size, size), size, size, true);
                if (table.size() > 60) table.clear();
                table.put(key, im);
            }
            return im;
        } catch (Throwable e) {
            return null;
        }
    }
}
