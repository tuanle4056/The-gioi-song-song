import javax.microedition.lcdui.*;

/** Màn hình tiêu đề kiểu anime: hai thế giới song song, Tuấn và Hoa. */
public class Title {
    private static Image art;

    public static void draw(Graphics g, int w, int h, int tick) {
        for (int i = 0; i < 24; i++) { // trời xanh chuyển hồng đào
            g.setColor(((110 + i * 6) << 16) | ((180 + i * 2) << 8) | (240 - i * 2));
            g.fillRect(0, h * i / 24, w, h / 24 + 1);
        }
        g.setColor(0xFFFFFF);
        for (int i = 0; i < 4; i++) g.fillArc(i * w / 3 - 20, 30 + (i & 1) * 50, 90, 24, 0, 360);
        if (art == null) {
            try {
                art = Image.createImage("/avatar.png");
            } catch (Exception e) {
                art = null;
            }
        }
        if (art != null) g.drawImage(art, 4, h - art.getHeight() - 6, Graphics.TOP | Graphics.LEFT);
        for (int i = 0; i < 26; i++) { // cánh hoa / tuyết rơi
            int x = (i * 53 + tick / (40 + i % 3 * 15)) % w, y = (i * 41 + tick / (25 + i % 4 * 8)) % h;
            g.setColor((i & 1) == 0 ? 0xFFFFFF : 0xFFB7D0);
            g.fillArc(x, y, 5, 4, 0, 360);
        }
    }
}
