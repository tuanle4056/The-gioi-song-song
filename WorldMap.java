import java.util.Random;
import java.util.Vector;

/**
 * 6 bản đồ: 0 Đường phố, 1 Sân trường, 2 Bãi luyện tập, 3 Đê sông, 4 Rừng Quỷ, 5 Hang Yêu Vương.
 * Địa hình sinh ngẫu nhiên cố định (seed theo id), điểm NPC/sự kiện lấy từ Story được dọn trống.
 */
public class WorldMap {
    public static final int FLOOR = 0, WALL = 1, TREE = 2, GRASS = 3, PORTAL = 4, INN = 5, SHOP = 6, WATER = 7;

    public int id, w, h, base;
    public byte[][] t; // t[y][x]
    public String name;
    public int cFloor, cGrass, cBlock;
    public Vector portals = new Vector(); // int[]{x, y, toMap, toX, toY}

    public boolean blocked(int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return true;
        int v = t[y][x];
        return v == WALL || v == TREE || v == WATER;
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
        clear(ix, iy, 1);
    }

    private void setSpecial(int x, int y, int type) {
        clear(x, y, 1);
        t[y][x] = (byte) type;
    }

    public static WorldMap create(int id) {
        WorldMap m = new WorldMap();
        m.id = id;
        int block = TREE, density = 0;
        switch (id) {
            case 0:
                m.name = "Đường phố"; m.w = 24; m.h = 12; m.base = FLOOR; block = TREE; density = 4;
                m.cFloor = 0x8A8A92; m.cGrass = 0x3F8F3F; m.cBlock = 0x2E6B2E;
                break;
            case 1:
                m.name = "Sân trường"; m.w = 20; m.h = 15; m.base = FLOOR; block = TREE; density = 4;
                m.cFloor = 0xC8B070; m.cGrass = 0x3F8F3F; m.cBlock = 0x2E6B2E;
                break;
            case 2:
                m.name = "Bãi luyện tập"; m.w = 28; m.h = 18; m.base = GRASS; block = TREE; density = 8;
                m.cFloor = 0x8A7A4A; m.cGrass = 0x4F9F3F; m.cBlock = 0x2F7F2F;
                break;
            case 3:
                m.name = "Đê sông"; m.w = 30; m.h = 9; m.base = FLOOR; block = WATER; density = 0;
                m.cFloor = 0x9A8A5A; m.cGrass = 0x3F8F3F; m.cBlock = 0x2A5AA0;
                break;
            case 4:
                m.name = "Rừng Quỷ"; m.w = 32; m.h = 24; m.base = GRASS; block = TREE; density = 13;
                m.cFloor = 0x5A4A3A; m.cGrass = 0x2F6A3A; m.cBlock = 0x123A1C;
                break;
            default:
                m.name = "Hang Yêu Vương"; m.w = 44; m.h = 12; m.base = GRASS; block = WALL; density = 9;
                m.cFloor = 0x442244; m.cGrass = 0x3A2A3C; m.cBlock = 0x1A1020;
                break;
        }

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

        // cổng dịch chuyển giữa các khu
        switch (id) {
            case 1: m.addPortal(19, 7, 2, 1, 9); break;
            case 2: m.addPortal(0, 9, 1, 18, 7); m.addPortal(27, 9, 3, 1, 5); break;
            case 3: m.addPortal(0, 5, 2, 26, 9); m.addPortal(29, 5, 4, 1, 12); break;
            case 4: m.addPortal(0, 12, 3, 28, 5); break;
            case 5: m.addPortal(0, 6, 4, 29, 12); break;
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
                m.clear(30, 12, 1);
                m.t[12][31] = (byte) PORTAL; // Cổng Hang (kiểm tra cấp trong Story)
                break;
            case 5:
                m.setSpecial(4, 3, INN);
                m.setSpecial(8, 3, SHOP);
                m.setSpecial(30, 6, INN);
                m.setSpecial(28, 3, SHOP);
                break;
        }
        return m;
    }
}
