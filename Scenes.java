import java.io.DataInputStream;
import java.io.InputStream;
import javax.microedition.lcdui.*;

/** Ảnh cảnh truyện, chân dung và clip xe tải (gói trong scenes.dat), cùng hiệu ứng mờ dần. */
public class Scenes {
    private static final int TL = Graphics.TOP | Graphics.LEFT;
    private static Image scene, extra, face;
    public static boolean bigBoss; // Yêu Vương đã biến hình
    private static int sceneId = -1, extraId = -1, faceId = -1;

    private static Image load(int n) {
        try {
            InputStream raw = Scenes.class.getResourceAsStream("/scenes.dat");
            DataInputStream in = new DataInputStream(raw);
            int count = in.readUnsignedShort(), skip = 0, len = 0;
            for (int i = 0; i < count; i++) {
                int l = in.readInt();
                if (i < n) skip += l;
                if (i == n) len = l;
            }
            while (skip > 0) {
                int k = in.skipBytes(skip);
                if (k <= 0) break;
                skip -= k;
            }
            byte[] b = new byte[len];
            in.readFully(b);
            raw.close(); // KHÔNG gọi in.close(): J2ME không có FilterInputStream
            return Image.createImage(b, 0, len);
        } catch (Exception e) {
            return null;
        }
    }

    private static Image scene(int n) {
        if (sceneId != n) {
            scene = null;
            scene = load(n);
            sceneId = n;
        }
        return scene;
    }

    /** Lia máy chậm trên ảnh lớn hơn màn hình. bob = nhún theo nhịp bước. */
    private static void pan(Graphics g, Image im, int w, int h, int t, int bob) {
        if (im == null) return;
        int k = Math.min(t, 8000);
        int x = (w - im.getWidth()) / 2 + 8 - k / 500;
        int y = (h - im.getHeight()) / 2 + 6 - k / 700 + bob;
        g.drawImage(im, x, y, TL);
    }

    private static void rain(Graphics g, int w, int h, int t) {
        g.setColor(0xAABBDD);
        for (int i = 0; i < 40; i++) {
            int x = (i * 53) % w, y = (i * 37 + t / 2) % h;
            g.drawLine(x, y, x - 2, y + 9);
        }
    }

    private static Image sprite(int n) {
        if (extraId != n) {
            extra = null;
            extra = load(n);
            extraId = n;
        }
        return extra;
    }

    /** Đàn quái vỗ cánh bay lượn. */
    private static void fly(Graphics g, int w, int h, int t) {
        g.setColor(0x1A0E16);
        for (int i = 0; i < 6; i++) {
            int x = (i * 71 + t / (14 + i * 3)) % (w + 40) - 20;
            if ((i & 1) == 1) x = w - x;
            int y = 14 + (i * 29) % 70 + Math.abs((t / 40 + i * 9) % 24 - 12);
            int s = 6 + i % 3 * 3, f = (t / 130 + i) % 2 == 0 ? -s / 2 : s / 3;
            g.fillTriangle(x, y, x - s * 2, y + f, x - s / 2, y + s / 2);
            g.fillTriangle(x, y, x + s * 2, y + f, x + s / 2, y + s / 2);
            g.fillArc(x - s / 2, y - 2, s, s, 0, 360);
        }
    }

    /** Sét loé và đốm sáng bay lên. */
    private static void light(Graphics g, int w, int h, int t) {
        g.setColor(0xFFF2AA);
        for (int i = 0; i < 14; i++) {
            int y = h - (i * 47 + t / 25) % h;
            g.fillRect((i * 89 + t / 90) % w, y, 2, 2);
        }
        if (t % 2600 < 120) {
            g.setColor(0xFFFFFF);
            int x = (t / 2600 * 97 + 60) % w, y = 0;
            for (int i = 0; i < 6; i++) {
                int nx = x + ((i & 1) == 0 ? 11 : -7);
                g.drawLine(x, y, nx, y + 14);
                g.drawLine(x + 1, y, nx + 1, y + 14);
                x = nx;
                y += 14;
            }
        }
    }

    public static void blendAt(Graphics g, int[] p, int w, int h, int y, int a) {
        int al = a << 24;
        for (int i = 0; i < p.length; i++) p[i] = (p[i] & 0x00FFFFFF) | al;
        g.drawRGB(p, 0, w, 0, y, w, h, true);
    }

    private static final Image[] foeArt = new Image[6];

    /** Hình toàn thân của tướng và Yêu Vương trong trận; null nếu là quái khác. */
    public static Image foe(String name) {
        String[] names = {"Tướng Thiết Giáp", "Tướng Độc Nhện", "Tướng Hỏa Long", "Tướng Ảnh Ma", "Yêu Vương", "Yêu Vương Khổng Lồ"};
        for (int i = 0; i < 6; i++) {
            if (!names[i].equals(name)) continue;
            if (foeArt[i] == null) foeArt[i] = load(73 + i);
            return foeArt[i];
        }
        return null;
    }

    /** id: 1 đầu game, 2 bị vây, 3 GVCN, 4 Hoa khóc, 5 đi trên hè, 7 xe tải. t = ms từ lúc hiện cảnh. */
    public static void draw(Graphics g, int id, int w, int h, int t) {
        g.setColor(0x000000);
        g.fillRect(0, 0, w, h);
        if (id == 12) { // quái tổng tấn công
            pan(g, scene(47), w, h, t, 0);
            fly(g, w, h, t);
            light(g, w, h, t);
        } else if (id == 13) { // Yêu Vương trồi lên, đất rung
            int q = t < 1800 ? (t / 50 % 3 - 1) * 5 : 0;
            Image bg = scene(48);
            if (bg != null) g.drawImage(bg, -8 + q, -6 - q / 2, TL);
            Image s = sprite(49);
            int up = t < 1500 ? (1500 - t) * 190 / 1500 : 0;
            if (s != null) g.drawImage(s, 19 - 8 + q, 73 - 6 + up, TL);
            if ((t > 1500 && t < 1640) || (t > 100 && t < 200)) {
                g.setColor(0xFF3030);
                g.fillRect(0, 0, w, h);
            }
        } else if (id == 16) {
            pan(g, scene(50), w, h, 0, 0);
            light(g, w, h, t);
        } else if (id == 14 || id == 15) { // 14: ngoái nhìn, 15: Tuấn bỏ chạy
            if (id == 14) {
                pan(g, scene(51), w, h, 0, 0);
            } else {
                Image bg = scene(52);
                if (bg != null) g.drawImage(bg, -8, -6, TL);
                Image s = sprite(53);
                int x = 261 - 8 + t / 14, y = 141 - 6 - t / 90 + (t / 110 % 2) * 3;
                if (s != null && x < w) g.drawImage(s, x, y, TL);
            }
            light(g, w, h, t);
        } else if (id == 17) { // Hoa chạy đuổi theo Tuấn
            Image bg = scene(54);
            if (bg != null) g.drawImage(bg, -8, -6, TL);
            Image s = sprite(55);
            int k = Math.max(0, 2200 - t);
            if (s != null) g.drawImage(s, 101 - 8 - k / 22, 67 - 6 - k / 110 - (k > 0 ? (t / 130 % 2) * 3 : 0), TL);
            rain(g, w, h, t);
        } else if (id == 18) { // clip Hoa hy sinh trên đê: 16 khung, mỗi khung 0,8 giây
            Image im = scene(57 + Math.min(15, t / 800));
            if (im != null) g.drawImage(im, (w - im.getWidth()) / 2, (h - im.getHeight()) / 2, TL);
        } else if (id == 19) {
            pan(g, scene(56), w, h, t, 0);
        } else if (id == 5) {
            int bob = (t / 280) % 2 * 2;
            pan(g, scene(4), w, h, t, bob);
            if (t > 1200) { // ánh mắt Hoa hiện dần trong tâm trí
                if (extraId != 5) {
                    extra = load(5);
                    extraId = 5;
                }
                if (extra != null) {
                    Image m = Image.createImage(w, h);
                    pan(m.getGraphics(), extra, w, h, t, bob);
                    blend(g, grab(m, w, h), w, h, Math.min(255, (t - 1200) / 8));
                }
            }
            rain(g, w, h, t);
        } else if (id == 7) {
            int f = t < 900 ? 26 : Math.min(25, 10 + (t - 900) / 140);
            Image im = scene(f);
            int j = (f > 15 && t < 3600) ? (t / 40 % 3 - 1) * 4 : 0;
            if (im != null) g.drawImage(im, (w - im.getWidth()) / 2 + j, (h - im.getHeight()) / 2 - j, TL);
            if (t > 3150 && t < 3600) { // đèn pha loá trắng màn hình
                g.setColor(0xFFFFFF);
                g.fillRect(0, 0, w, h);
            }
        } else if (id == 8) { // quái tràn vào, mưa bẩn màu đen
            pan(g, scene(40), w, h, t, 0);
            g.setColor(0x0A0808);
            for (int i = 0; i < 55; i++) {
                int x = (i * 61) % w, y = (i * 43 + t * (3 + i % 3) / 8) % h;
                g.fillRect(x, y, 2, 6 + i % 5);
            }
            fly(g, w, h, t);
            light(g, w, h, t);
        } else if (id == 9) { // con quái lao về phía Hoa và Tuấn
            pan(g, scene(41), w, h, 0, 0);
            int k = Math.min(1000, t / 2); // 2 giây
            int s = k < 333 ? 0 : k < 666 ? 1 : 2;
            if (extraId != 44 + s) {
                extra = load(44 + s);
                extraId = 44 + s;
            }
            int j = k < 1000 ? 0 : (t / 60 % 3 - 1) * 2;
            if (extra != null) g.drawImage(extra, k * 60 / 1000 + j, 4 + k * 34 / 1000, TL);
            fly(g, w, h, t);
            light(g, w, h, t);
        } else if (id == 10 || id == 11) {
            pan(g, scene(id + 32), w, h, t, 0);
            fly(g, w, h, t);
            if (id == 10) { // tia sáng từ bàn tay Tuấn
                int x = w * 53 / 100, y = h * 43 / 100;
                for (int i = 0; i < 9; i++) {
                    int len = (t / 3 + i * 37) % 170;
                    g.setColor((i & 1) == 0 ? 0xFFFFFF : 0xFFEE88);
                    g.drawLine(x - len, y - len * (i + 2) / 16, x - len - 18, y - (len + 18) * (i + 2) / 16);
                }
            }
            if (id == 10 && t < 250) {
                g.setColor(0xFFFFFF);
                g.fillRect(0, 0, w, h);
            }
        } else {
            pan(g, scene(id - 1), w, h, t, 0);
        }
    }

    /** Cảnh có người đứng ở nửa dưới: đưa khung thoại lên trên. */
    public static boolean topBox(int img) {
        return img >= 13 && img <= 16;
    }

    private static int[] glass;

    /** Khung thoại trong suốt, chỉ ám chút màu xanh đậm. */
    public static void glassBox(Graphics g, int y, int w, int bh) {
        if (glass == null || glass.length != w * 8) {
            glass = new int[w * 8];
            for (int i = 0; i < glass.length; i++) glass[i] = 0x50000030;
        }
        for (int k = 0; k < bh; k += 8) g.drawRGB(glass, 0, w, 0, y + k, w, Math.min(8, bh - k), true);
    }

    /** Chân dung 80x80 đặt ngay trên góc trái khung thoại. */
    public static void portrait(Graphics g, String name, String text, int img, int boxY) {
        int n = -1;
        if (bigBoss && text.startsWith("Yêu Vương hóa")) name = "Yêu Vương";
        if (name.equals("Tuấn")) n = 6;
        else if (name.equals("Hoa")) n = (img == 2 || img == 3) ? 8 : 7;
        else if (name.equals("GVCN")) n = 9;
        else if (name.equals("Thợ rèn")) n = 38;
        else if (name.equals("Dân làng")) n = 39;
        else if (name.equals("Trưởng thôn")) n = 27;
        else if (name.equals("Cảnh sát")) n = 28;
        else if (name.equals("Y tá")) n = 29;
        else if (name.equals("Bạn học")) n = 30;
        else if (name.equals("Hiệu trưởng")) n = 31;
        else if (name.equals("Tướng Thiết Giáp")) n = 32;
        else if (name.equals("Tướng Độc Nhện")) n = 33;
        else if (name.equals("Tướng Hỏa Long")) n = 34;
        else if (name.equals("Tướng Ảnh Ma")) n = 35;
        else if (name.equals("Yêu Vương")) n = bigBoss ? 37 : 36;
        if (n < 0) return;
        if (faceId != n) {
            face = load(n);
            faceId = n;
        }
        if (face == null) return;
        int y = Math.max(0, boxY - 80);
        int x = name.equals("Tuấn") ? g.getClipWidth() - 84 : 4;
        if (topBox(img)) x = g.getClipWidth() * 3 / 10; // dưới khung, giữa sân trống
        g.drawImage(face, x, y, TL);
    }

    public static int[] grab(Image im, int w, int h) {
        int[] p = new int[w * h];
        im.getRGB(p, 0, w, 0, 0, w, h);
        return p;
    }

    /** Vẽ đè mảng điểm ảnh với độ đậm a (0..255). */
    public static void blend(Graphics g, int[] p, int w, int h, int a) {
        int al = a << 24;
        for (int i = 0; i < p.length; i++) p[i] = (p[i] & 0x00FFFFFF) | al;
        g.drawRGB(p, 0, w, 0, 0, w, h, true);
    }
}
