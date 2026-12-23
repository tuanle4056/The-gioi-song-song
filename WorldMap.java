import java.util.Random;
import java.util.Vector;

/**
 * 17 bản đồ, địa hình sinh ngẫu nhiên cố định (seed theo id).
 * 0 Đường phố | 1 Sân trường | 2 Bãi luyện tập | 3 Đê sông | 4 Rừng rậm | 5 Hang Yêu Vương | 6 LÀNG QUÊ (bản đồ chính)
 * 7 Đồn cảnh sát | 8 Trạm y tế | 9 Siêu thị | 10 Nghĩa địa | 11 Đầm lầy | 12 Khu chợ | 13 Nhà máy | 14 Hầm mỏ | 15 Bờ biển | 16 Núi tuyết
 * Làng quê có 15 cổng dẫn tới các bản đồ; mọi bản đồ khác có 1 cổng trở về làng ở rìa trái.
 */
public class WorldMap {
    public static final int FLOOR = 0, WALL = 1, TREE = 2, GRASS = 3, PORTAL = 4, INN = 5, SHOP = 6, WATER = 7, TOWER = 8, ARENA = 9, PLAY = 10, BOARD = 11;
    public static final int N = 17;
    public static final int VILLAGE = 6;

    public static final String[] NAME = {"Đường phố", "Sân trường", "Bãi luyện tập", "Con đê", "Rừng rậm", "Hang Yêu Vương",
        "Làng quê", "Đồn cảnh sát", "Trạm y tế", "Siêu thị", "Nghĩa địa", "Đầm lầy", "Khu chợ", "Nhà máy bỏ hoang",
        "Hầm mỏ", "Bờ biển", "Núi tuyết"};
    private static final int[] W = {24, 28, 28, 30, 32, 44, 56, 22, 22, 26, 28, 30, 28, 30, 32, 34, 32};
    private static final int[] H = {12, 20, 18, 9, 24, 12, 30, 16, 16, 16, 20, 20, 18, 18, 20, 16, 22};
    private static final int[] BASE = {0, 0, 3, 0, 3, 3, 0, 0, 0, 0, 3, 3, 0, 0, 3, 0, 3};
    private static final int[] BLOCK = {2, 2, 2, 7, 2, 1, 2, 1, 1, 1, 2, 7, 1, 1, 1, 7, 2};
    private static final int[] DENS = {4, 4, 8, 0, 13, 9, 2, 10, 8, 12, 10, 12, 10, 14, 14, 6, 11};
    private static final int[][] COL = {
        {0x8A8A92, 0x3F8F3F, 0x2E6B2E}, {0xC8B070, 0x3F8F3F, 0x2E6B2E}, {0x8A7A4A, 0x4F9F3F, 0x2F7F2F},
        {0x9A8A5A, 0x3F8F3F, 0x2A5AA0}, {0x5A4A3A, 0x2F6A3A, 0x123A1C}, {0x442244, 0x3A2A3C, 0x1A1020},
        {0xB8A468, 0x4F9F3F, 0x2F7F2F}, {0x6A6A7A, 0x555566, 0x333344}, {0xD8E4E8, 0xB8C8CC, 0x8899AA},
        {0xC8C0B0, 0xA8A090, 0x886644}, {0x4A4A55, 0x3A5A3A, 0x20202A}, {0x5A6A3A, 0x4A6A30, 0x2A5A50},
        {0xC8A878, 0xA8884A, 0x8A5A2A}, {0x66666A, 0x55555A, 0x333336}, {0x6A5A4A, 0x5A4A3A, 0x2A2218},
        {0xE0D090, 0xC8B878, 0x2A8AC0}, {0xE8F0F8, 0xD0E0F0, 0x8AA0B8}
    };

    // 15 cổng trong làng: bản đồ đích và vị trí (hàng trên y=0, hàng dưới y=29)
    public static final int[] GATE_MAP = {1, 7, 8, 9, 3, 4, 2, 10, 11, 12, 13, 14, 15, 16, 5};
    public static final int[] GATE_X = {4, 11, 18, 25, 32, 39, 46, 52, 5, 12, 19, 26, 33, 40, 47};
    public static final int[] GATE_Y = {3, 3, 3, 3, 3, 3, 3, 3, 26, 26, 26, 26, 26, 26, 26};

    public int id, w, h, base;
    public byte[][] t; // t[y][x]
    public String name;
    public int cFloor, cGrass, cBlock;
    public int spawnX = 1, spawnY = 1;
    public Vector portals = new Vector(); // int[]{x, y, toMap, toX, toY}

    public static int gateOf(int mapId) {
        for (int i = 0; i < GATE_MAP.length; i++) if (GATE_MAP[i] == mapId) return i;
        return -1;
    }

    /** Hàng của cổng trở về làng (ở rìa trái) của bản đồ m. */
    public static int returnRow(int m) {
        return m == 3 ? 5 : H[m] / 2;
    }

    public boolean blocked(int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return true;
        int v = t[y][x];
        return v == WALL || v == TREE || v == WATER;
    }

    public boolean walkable(int x, int y) {
        if (blocked(x, y)) return false;
        int v = t[y][x];
        return v == FLOOR || v == GRASS;
    }

    public int[] portalAt(int x, int y) {
        for (int i = 0; i < portals.size(); i++) {
            int[] p = (int[]) portals.elementAt(i);
            if (p[0] == x && p[1] == y) return p;
        }
        return null;
    }

    private void clear(int cx, int cy, int rad) {
        for (int y = cy - rad; y <= cy + rad; y++) {
            for (int x = cx - rad; x <= cx + rad; x++) {
                if (x >= 1 && y >= 1 && x <= w - 2 && y <= h - 2) t[y][x] = (byte) base;
            }
        }
    }

    private void addPortal(int x, int y, int toMap, int toX, int toY) {
        t[y][x] = (byte) PORTAL;
        portals.addElement(new int[] {x, y, toMap, toX, toY});
        int ix = (x == 0) ? 1 : (x == w - 1 ? w - 2 : x);
        int iy = (y == 0) ? 1 : (y == h - 1 ? h - 2 : y);
        clear(ix, iy, 2);
        t[y][x] = (byte) PORTAL;
    }

    private void setSpecial(int x, int y, int type) {
        clear(x, y, 1);
        t[y][x] = (byte) type;
    }

    public static WorldMap create(int id) {
        WorldMap m = new WorldMap();
        m.id = id;
        m.name = NAME[id];
        m.w = W[id];
        m.h = H[id];
        m.base = BASE[id];
        m.cFloor = COL[id][0];
        m.cGrass = COL[id][1];
        m.cBlock = COL[id][2];
        int block = BLOCK[id], density = DENS[id];

        Random r = new Random(777 + id * 31);
        m.t = new byte[m.h][m.w];
        for (int y = 0; y < m.h; y++) {
            for (int x = 0; x < m.w; x++) {
                boolean border = (x == 0 || y == 0 || x == m.w - 1 || y == m.h - 1);
                if (border || U.rnd(r, 100) < density) m.t[y][x] = (byte) block;
                else m.t[y][x] = (byte) m.base;
            }
        }
        if (id == 3) { // đê: 4 hàng nước phía trên
            for (int y = 0; y <= 3; y++) for (int x = 0; x < m.w; x++) m.t[y][x] = (byte) WATER;
        }

        // cổng
        if (id == VILLAGE) {
            for (int i = 0; i < GATE_MAP.length; i++) {
                int dm = GATE_MAP[i];
                m.addPortal(GATE_X[i], GATE_Y[i], dm, 1, returnRow(dm));
            }
        } else if (id != 0) {
            int gi = gateOf(id);
            int iy = GATE_Y[gi] < 15 ? GATE_Y[gi] + 1 : GATE_Y[gi] - 1;
            int row = returnRow(id);
            m.spawnX = 1;
            m.spawnY = row;
            m.addPortal(0, row, VILLAGE, GATE_X[gi], iy);
        }

        // dọn chỗ cho NPC và vùng sự kiện của cốt truyện
        for (int i = 0; i < Story.NPC.length; i++) {
            int[] n = Story.NPC[i];
            if (n[0] == id) m.clear(n[1], n[2], 1);
        }
        for (int i = 0; i < Story.EV.length; i++) {
            int[] e = Story.EV[i];
            if (e[0] != id) continue;
            for (int y = e[2]; y <= e[4]; y++) for (int x = e[1]; x <= e[3]; x++) m.clear(x, y, 0);
        }

        int[] deco = Decor.spots(id);
        for (int i = 0; id != 3 && i < deco.length; i += 3) {
            m.clear(deco[i + 1], deco[i + 2], 0);
            m.clear(deco[i + 1] + 1, deco[i + 2], 0);
        }

        // chỗ làm việc làng và đồ cần nhặt
        for (int i = 0; i < Jobs.J.length; i++) {
            if (Jobs.J[i][1] != id || Jobs.J[i][0] == 2) continue;
            if (Jobs.J[i][0] == 1) m.clear(8, returnRow(id) - 1, 1);
            else for (int k = 0; k < 5; k++) m.clear(4 + 4 * k, returnRow(id) + (k % 2 == 0 ? -1 : 1), 1);
        }

        // điểm xuất hiện / hồi sinh và các ô đặc biệt
        switch (id) {
            case 0:
                m.clear(7, 6, 2); m.clear(5, 6, 1);
                break;
            case 1:
                m.clear(10, 10, 2);
                m.setSpecial(4, 4, INN);
                m.setSpecial(8, 4, SHOP);
                break;
            case 2:
                m.setSpecial(4, 3, INN);
                break;
            case 4:
                m.setSpecial(3, 9, INN);
                m.setSpecial(6, 9, SHOP);
                break;
            case 5:
                m.setSpecial(4, 3, INN);
                m.setSpecial(8, 3, SHOP);
                m.setSpecial(30, 6, INN);
                m.setSpecial(28, 3, SHOP);
                break;
            case 6:
                m.clear(28, 14, 4);
                m.setSpecial(6, 8, INN);     // nhà: nghỉ ngơi hồi HP/MP
                m.setSpecial(12, 8, SHOP);   // cửa hàng
                m.setSpecial(46, 10, TOWER); // Tháp thử thách
                m.setSpecial(52, 10, ARENA); // Đấu trường
                m.setSpecial(49, 10, PLAY);  // Khu vui chơi
                m.setSpecial(34, 8, BOARD);  // Bảng việc làng
                m.spawnX = 28;
                m.spawnY = 12;
                break;
        }
        return m;
    }
}
