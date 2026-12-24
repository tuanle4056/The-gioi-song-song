import javax.microedition.lcdui.*;

/** Hạt hiệu ứng trong trận, rung màn hình và thời tiết trên bản đồ. */
public class Fx {
    private static final int N = 90;
    private static final int[] x = new int[N], y = new int[N], vx = new int[N], vy = new int[N],
            life = new int[N], col = new int[N], kind = new int[N];   // 0 hạt 1 vệt chém 2 vòng 3 sét 4 sao
    private static int head;
    public static int shake;

    private static void add(int k, int px, int py, int dx, int dy, int ms, int c) {
        int i = head;
        head = (head + 1) % N;
        kind[i] = k;
        x[i] = px * 16;
        y[i] = py * 16;
        vx[i] = dx;
        vy[i] = dy;
        life[i] = ms;
        col[i] = c;
    }

    public static void burst(int px, int py, int c, int n) {
        for (int i = 0; i < n; i++) add(0, px, py, U.rnd(49) - 24, U.rnd(49) - 32, 300 + U.rnd(300), c);
    }

    public static void hit(int px, int py) {
        add(1, px, py, 0, 0, 220, 0xFFFFFF);
        burst(px, py, 0xFFCC33, 10);
        shake = 220;
    }

    public static void heal(int px, int py) {
        for (int i = 0; i < 10; i++) add(4, px + U.rnd(30) - 15, py + U.rnd(20), 0, -10 - U.rnd(10), 500 + U.rnd(300), 0x66FF88);
        add(2, px, py + 8, 0, 0, 450, 0x66FF88);
    }

    /** Hiệu ứng riêng theo loại chiêu (Hero.E_*). */
    public static void skill(int eff, int px, int py) {
        if (eff == 1 || eff == 3) {
            add(1, px - 6, py - 4, 0, 0, 350, eff == 3 ? 0xFF3344 : 0x88DDFF);
            add(1, px + 6, py + 4, 0, 0, 420, eff == 3 ? 0xFF3344 : 0x88DDFF);
        } else if (eff == 2) {
            burst(px, py, 0xFF7722, 16);
            add(2, px, py, 0, 0, 500, 0xFFAA22);
        } else if (eff == 4 || eff == 5) {
            heal(px, py);
        } else if (eff == 6) {
            add(2, px, py, 0, 0, 700, 0x66CCFF);
            add(2, px, py, 0, 0, 500, 0xFFFFFF);
        } else {
            add(3, px, py, 0, 0, 380, 0xFFFF66);
            for (int i = 0; i < 4; i++) add(4, px - 18 + i * 12, py - 22, 0, 0, 800, 0xFFEE33);
        }
    }

    public static void update(int dt) {
        if (shake > 0) shake -= dt;
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            life[i] -= dt;
            x[i] += vx[i] * dt / 20;
            y[i] += vy[i] * dt / 20;
            if (kind[i] == 0) vy[i] += dt / 25;
        }
    }

    public static void draw(Graphics g) {
        for (int i = 0; i < N; i++) {
            if (life[i] <= 0) continue;
            int px = x[i] / 16, py = y[i] / 16, t = life[i];
            g.setColor(col[i]);
            if (kind[i] == 0) g.fillRect(px, py, 3, 3);
            else if (kind[i] == 1) {
                for (int k = 0; k < 3; k++) g.drawLine(px + 18 - k, py - 18, px - 18 - k, py + 18);
            } else if (kind[i] == 2) {
                int r = 8 + Math.max(0, 600 - t) / 16;
                g.drawArc(px - r, py - r, r * 2, r * 2, 0, 360);
                g.drawArc(px - r + 1, py - r + 1, r * 2 - 2, r * 2 - 2, 0, 360);
            } else if (kind[i] == 3) {
                int lx = px;
                for (int yy = 0; yy < py; yy += 14) {
                    int nx = px + ((yy / 14 & 1) == 0 ? 8 : -8);
                    g.drawLine(lx, yy, nx, yy + 14);
                    g.drawLine(lx + 1, yy, nx + 1, yy + 14);
                    lx = nx;
                }
            } else {
                g.fillRect(px - 3, py, 7, 1);
                g.fillRect(px, py - 3, 1, 7);
            }
        }
    }

    /** Tuyết ở núi tuyết, lá rơi ở rừng, đom đóm ở đầm lầy và nghĩa địa. */
    public static void weather(Graphics g, int map, int w, int h, int tick) {
        int c = map == 16 ? 0xFFFFFF : (map == 4 || map == 2 ? 0xC8A838 : (map == 10 || map == 11 ? 0xAAFF66 : -1));
        if (c < 0) return;
        g.setColor(c);
        for (int i = 0; i < 24; i++) {
            int px = (i * 53 + tick / (30 + i % 4 * 9)) % w, py = (i * 41 + tick / (18 + i % 3 * 7)) % h;
            if (map == 10 || map == 11) {
                if (((tick / 300 + i) & 3) != 0) g.fillRect((i * 67 + (tick / 90 + i * 9) % 20) % w, (i * 31) % h, 2, 2);
            } else g.fillArc(px, py, 4, map == 16 ? 4 : 3, 0, 360);
        }
    }
}
