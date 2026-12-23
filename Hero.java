import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Nhân vật điều khiển được. kind: 0 Tuấn, 1 Hoa, 2 GVCN, 3 Hiệu trưởng, 4 Bạn học, 5 Cảnh sát.
 * Chỉ số khởi điểm HP/MP đã nhân 3 (ATK/DEF giữ nguyên). Học thêm chiêu ở Lv10, Lv20, Lv30.
 * Trang bị: 1 vũ khí + 1 áo (xem Items).
 */
public class Hero {
    public static final int E_SINGLE = 1, E_ALL = 2, E_BLEED = 3, E_HEAL = 4, E_HEALALL = 5, E_SHIELD = 6, E_STUN = 7, E_STUNALL = 8;

    // tên chiêu theo từng nhân vật (4 chiêu: Lv1, Lv10, Lv20, Lv30)
    public static final String[][] SKN = {
        {"Quyền Lực", "Xung Kích", "Bom Xăng", "Thiên Hà Quyền"},
        {"Chữa lành", "Hồi xuân", "Ánh sáng", "Phép lành"},
        {"Hồi sức", "Ném phấn", "Phạt cả lớp", "Đại hồi sức"},
        {"Kết giới", "Quyền uy", "Bom Xăng", "Thiên kết giới"},
        {"Liên hoàn", "Ném cặp", "Bom Xăng", "Cuồng phong"},
        {"Còi hú", "Xả đạn", "Lựu đạn khói", "Bắn tỉa"}
    };
    // {MP, hồi chiêu (lượt), hiệu ứng, sức mạnh %, cấp học}
    public static final int[][][] SKD = {
        {{5, 1, E_SINGLE, 200, 1}, {12, 2, E_ALL, 130, 10}, {30, 4, E_BLEED, 90, 20}, {50, 5, E_SINGLE, 500, 30}},
        {{8, 2, E_HEAL, 100, 1}, {20, 3, E_HEALALL, 70, 10}, {30, 3, E_ALL, 120, 20}, {50, 6, E_HEALALL, 150, 30}},
        {{10, 2, E_HEALALL, 45, 1}, {12, 2, E_ALL, 100, 10}, {30, 5, E_STUNALL, 60, 20}, {50, 6, E_HEALALL, 110, 30}},
        {{10, 2, E_SHIELD, 2, 1}, {14, 2, E_SINGLE, 230, 10}, {30, 4, E_BLEED, 90, 20}, {50, 6, E_SHIELD, 3, 30}},
        {{5, 1, E_SINGLE, 160, 1}, {12, 2, E_ALL, 115, 10}, {30, 4, E_BLEED, 90, 20}, {50, 5, E_SINGLE, 450, 30}},
        {{8, 2, E_STUN, 100, 1}, {14, 2, E_ALL, 130, 10}, {30, 4, E_STUNALL, 80, 20}, {50, 5, E_SINGLE, 480, 30}}
    };

    public String name;
    public int kind;
    public int lv = 1, exp = 0, expNext;
    public int hp, maxHp, mp, maxMp, atk, def;
    public int wId, aId, bAtk, bDef, bHp;
    private int baseHp, gHp, gMp, gAtk, gDef;

    public Hero(int kind, String name, int hp, int mp, int atk, int def, int gHp, int gMp, int gAtk, int gDef) {
        this.kind = kind;
        this.name = name;
        this.baseHp = hp;
        this.maxHp = hp;
        this.hp = hp;
        this.mp = this.maxMp = mp;
        this.atk = atk;
        this.def = def;
        this.gHp = gHp;
        this.gMp = gMp;
        this.gAtk = gAtk;
        this.gDef = gDef;
        expNext = need(1);
    }

    public static Hero make(int kind) {
        Hero h;
        switch (kind) {
            case 0: h = new Hero(0, "Tuấn", 90, 24, 6, 1, 16, 4, 4, 1); h.setLevel(3); break;
            case 1: h = new Hero(1, "Hoa", 84, 36, 5, 1, 12, 6, 3, 1); h.setLevel(3); break;
            case 2: h = new Hero(2, "GVCN", 120, 42, 7, 3, 14, 6, 3, 1); h.setLevel(8); break;
            case 3: h = new Hero(3, "H.Trưởng", 138, 36, 8, 4, 16, 5, 4, 1); h.setLevel(10); break;
            case 4: h = new Hero(4, "Bạn học", 108, 24, 8, 2, 14, 3, 4, 1); h.setLevel(3); break;
            default: h = new Hero(5, "Cảnh sát", 132, 24, 9, 4, 15, 3, 4, 1); h.setLevel(10); break;
        }
        return h;
    }

    public static int need(int lv) {
        return 30 + 25 * lv + 4 * lv * lv;
    }

    public boolean alive() {
        return hp > 0;
    }

    private void levelUp() {
        lv++;
        baseHp += gHp;
        maxMp += gMp;
        atk += gAtk;
        def += gDef;
        expNext = need(lv);
        recalc();
    }

    /** Cộng EXP, trả về số cấp vừa lên. */
    public int addExp(int e) {
        exp += e;
        int ups = 0;
        while (exp >= expNext) {
            exp -= expNext;
            levelUp();
            ups++;
        }
        if (ups > 0) {
            hp = maxHp;
            mp = maxMp;
        }
        return ups;
    }

    public void setLevel(int target) {
        while (lv < target) levelUp();
        exp = 0;
        hp = maxHp;
        mp = maxMp;
    }

    /** Số chiêu đã học. */
    public int skillCount() {
        int n = 0;
        for (int i = 0; i < 4; i++) if (SKD[kind][i][4] <= lv) n++;
        return n;
    }

    /** Mang trang bị, trả về id món cũ (0 nếu trống). */
    public int equip(int id) {
        int old;
        if (Items.TYPE[id] == 1) { old = wId; wId = id; }
        else { old = aId; aId = id; }
        recalc();
        return old;
    }

    private void recalc() {
        bAtk = Items.ATK[wId] + Items.ATK[aId];
        bDef = Items.DEF[wId] + Items.DEF[aId];
        bHp = Items.HP[wId] + Items.HP[aId];
        maxHp = baseHp + bHp;
        if (hp > maxHp) hp = maxHp;
    }

    public void write(DataOutputStream o) throws IOException {
        o.writeInt(lv); o.writeInt(exp); o.writeInt(expNext);
        o.writeInt(hp); o.writeInt(baseHp); o.writeInt(mp); o.writeInt(maxMp);
        o.writeInt(atk); o.writeInt(def);
        o.writeInt(wId); o.writeInt(aId);
    }

    public void read(DataInputStream i) throws IOException {
        lv = i.readInt(); exp = i.readInt(); expNext = i.readInt();
        hp = i.readInt(); baseHp = i.readInt(); mp = i.readInt(); maxMp = i.readInt();
        atk = i.readInt(); def = i.readInt();
        wId = i.readInt(); aId = i.readInt();
        expNext = need(lv);
        recalc();
    }
}
