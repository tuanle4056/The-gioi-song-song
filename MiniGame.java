import javax.microedition.lcdui.*;

/** 4 mini game của Khu vui chơi: 0 xếp gạch, 1 lật thẻ, 2 phím theo lượt, 3 bấm đúng lúc. */
public class MiniGame {
    public static final String[] NAME = {"Xếp gạch", "Lật thẻ", "Bấm phím nhanh", "Bấm đúng lúc"};
    private static final int UP = 1, DOWN = 2, LEFT = 4, RIGHT = 8, OK = 16, BACK = 64;
    private static final String[] DIR = {"LÊN", "XUỐNG", "TRÁI", "PHẢI"};
    private static final int[] PIECE = {0x00F0, 0x0066, 0x0072, 0x0036, 0x0063, 0x0071, 0x0074};
    public int type, best;
    public boolean over;
    private int streak, level, t, limit, want, pos, speed;
    private int[][] board = new int[14][8];
    private int piece, bx, by;
    private int[] card;
    private boolean[] open;
    private int cur, first = -1, second = -1;

    public MiniGame(int type) {
        this.type = type;
        if (type == 0) spawn();
        else if (type == 1) deal();
        else if (type == 2) next();
        else speed = 45;
    }

    public void update(int pr, int dt) {
        if (over) return;
        if ((pr & BACK) != 0) { over = true; return; }
        t += dt;
        if (type == 0) tetris(pr);
        else if (type == 1) cards(pr);
        else if (type == 2) {
            if ((pr & 15) != 0) {
                if ((pr & (1 << want)) != 0) { hit(); next(); }
                else over = true;
            } else if (t > limit) over = true;
        } else {
            pos = (pos + dt * speed / 1000) % 200;
            if ((pr & OK) != 0) {
                int x = pos < 100 ? pos : 200 - pos;
                if (x >= 30 && x <= 70) { hit(); speed += 4; }
                else over = true;
            }
        }
    }

    private void hit() {
        streak++;
        if (streak > best) best = streak;
    }

    private void next() {
        want = U.rnd(4);
        t = 0;
        limit = Math.max(1200, 3500 - streak * 60);
    }

    private boolean fits(int p, int x, int y) {
        for (int i = 0; i < 16; i++) {
            if ((p & (1 << i)) == 0) continue;
            int cx = x + i % 4, cy = y + i / 4;
            if (cx < 0 || cx >= 8 || cy >= 14 || (cy >= 0 && board[cy][cx] != 0)) return false;
        }
        return true;
    }

    private void spawn() {
        piece = PIECE[U.rnd(7)];
        bx = 2;
        by = 0;
        if (!fits(piece, bx, by)) over = true;
    }

    private void tetris(int pr) {
        if ((pr & LEFT) != 0 && fits(piece, bx - 1, by)) bx--;
        if ((pr & RIGHT) != 0 && fits(piece, bx + 1, by)) bx++;
        if ((pr & UP) != 0) {
            int r = 0;
            for (int i = 0; i < 16; i++) if ((piece & (1 << i)) != 0) r |= 1 << (i % 4 * 4 + 3 - i / 4);
            if (fits(r, bx, by)) piece = r;
        }
        if ((pr & OK) != 0) {
            while (fits(piece, bx, by + 1)) by++;
            t = 10000;
        }
        if ((pr & DOWN) == 0 && t < Math.max(300, 1000 - best * 20)) return;
        t = 0;
        if (fits(piece, bx, by + 1)) { by++; return; }
        for (int i = 0; i < 16; i++) if ((piece & (1 << i)) != 0) board[by + i / 4][bx + i % 4] = 1;
        for (int y = 0; y < 14; y++) {
            int n = 0;
            for (int x = 0; x < 8; x++) n += board[y][x];
            if (n < 8) continue;
            for (int k = y; k > 0; k--) System.arraycopy(board[k - 1], 0, board[k], 0, 8);
            board[0] = new int[8];
            hit();
        }
        spawn();
    }

    private void deal() {
        int n = Math.min(16, 6 + level * 2);
        card = new int[n];
        open = new boolean[n];
        for (int i = 0; i < n; i++) card[i] = i / 2;
        for (int i = n - 1; i > 0; i--) {
            int j = U.rnd(i + 1), s = card[i];
            card[i] = card[j];
            card[j] = s;
        }
        cur = 0;
        first = second = -1;
        limit = 60000 - Math.min(level, 5) * 3000;
        t = 0;
    }

    private void cards(int pr) {
        if (t > limit) { over = true; return; }
        int n = card.length;
        if ((pr & LEFT) != 0) cur = (cur + n - 1) % n;
        if ((pr & RIGHT) != 0) cur = (cur + 1) % n;
        if ((pr & UP) != 0 && cur >= 4) cur -= 4;
        if ((pr & DOWN) != 0 && cur + 4 < n) cur += 4;
        if ((pr & OK) == 0) return;
        if (second >= 0) {          // úp lại cặp sai
            open[first] = open[second] = false;
            first = second = -1;
        }
        if (open[cur]) return;
        open[cur] = true;
        if (first < 0) first = cur;
        else if (card[first] == card[cur]) {
            first = -1;
            hit();
            for (int i = 0; i < n; i++) if (!open[i]) return;
            level++;
            deal();
        } else {
            second = cur;
            streak = 0;
        }
    }

    public void draw(Graphics g, int w, int h) {
        int tl = Graphics.TOP | Graphics.LEFT;
        g.setColor(0x101028);
        g.fillRect(0, 0, w, h);
        g.setColor(0xFFDD66);
        g.drawString(NAME[type] + "  chuỗi " + best, 4, 2, tl);
        g.setColor(0xFFFFFF);
        if (type == 0) {
            int s = Math.max(4, (h - 44) / 14), ox = (w - 8 * s) / 2;
            g.drawRect(ox - 1, 21, 8 * s + 1, 14 * s + 1);
            for (int y = 0; y < 14; y++) {
                for (int x = 0; x < 8; x++) {
                    int i = (y - by) * 4 + x - bx;
                    boolean p = y >= by && y < by + 4 && x >= bx && x < bx + 4 && (piece & (1 << i)) != 0;
                    if (p || board[y][x] != 0) g.fillRect(ox + x * s, 22 + y * s, s - 1, s - 1);
                }
            }
        } else if (type == 1) {
            int cw = w / 4, ch = (h - 50) / 4;
            for (int i = 0; i < card.length; i++) {
                int x = i % 4 * cw + 3, y = 22 + i / 4 * ch;
                g.setColor(open[i] ? 0xEEEEEE : 0x3355AA);
                g.fillRect(x, y, cw - 6, ch - 4);
                g.setColor(0x000000);
                if (open[i]) g.drawString("" + (char) ('A' + card[i]), x + cw / 2 - 7, y + 2, tl);
                g.setColor(i == cur ? 0xFFDD00 : 0x101028);
                g.drawRect(x - 2, y - 2, cw - 3, ch - 1);
            }
            g.setColor(0xFFFFFF);
            g.drawString("Cấp " + (level + 1) + " - còn " + (limit - t) / 1000 + "s", 4, h - 26, tl);
        } else if (type == 2) {
            g.drawString("Bấm: " + DIR[want], w / 2 - 35, h / 2 - 20, tl);
            g.fillRect(10, h / 2 + 10, Math.max(0, (w - 20) * (limit - t) / limit), 8);
        } else {
            int x = pos < 100 ? pos : 200 - pos, bw = w - 20;
            g.drawString("OK khi vạch ở vùng xanh", 10, h / 2 - 30, tl);
            g.drawRect(10, h / 2, bw, 14);
            g.setColor(0x33CC55);
            g.fillRect(10 + bw * 30 / 100, h / 2 + 1, bw * 2 / 5, 13);
            g.setColor(0xFFFFFF);
            g.fillRect(10 + bw * x / 100, h / 2 - 4, 3, 22);
        }
        g.setColor(0x8888CC);
        g.drawString("Phím # / phải: nghỉ, nhận thưởng", 4, h - 13, tl);
    }
}
