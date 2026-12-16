import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Nhân vật điều khiển được. kind: 0 Tuấn, 1 Hoa, 2 GVCN, 3 Hiệu trưởng, 4 Bạn học, 5 Cảnh sát.
 * Cấp độ được giữ lại giữa các màn (không reset), chỉ tăng khi nhân vật thực sự chiến đấu.
 */
public class Hero {
    public String name;
    public int kind;
    public int lv = 1, exp = 0, expNext;
    public int hp, maxHp, mp, maxMp, atk, def;
    private int gHp, gMp, gAtk, gDef; // chỉ số tăng mỗi cấp

    public Hero(int kind, String name, int hp, int mp, int atk, int def, int gHp, int gMp, int gAtk, int gDef) {
        this.kind = kind;
        this.name = name;
        this.hp = this.maxHp = hp;
        this.mp = this.maxMp = mp;
        this.atk = atk;
        this.def = def;
        this.gHp = gHp;
        this.gMp = gMp;
        this.gAtk = gAtk;
        this.gDef = gDef;
        expNext = need(1);
    }

    /** Tạo nhân vật với cấp khởi điểm của họ. */
    public static Hero make(int kind) {
        Hero h;
        switch (kind) {
            case 0: h = new Hero(0, "Tuấn", 30, 8, 6, 1, 12, 3, 3, 1); break;
            case 1: h = new Hero(1, "Hoa", 28, 12, 5, 1, 9, 4, 2, 1); h.setLevel(2); break;
            case 2: h = new Hero(2, "GVCN", 40, 14, 7, 3, 10, 4, 2, 1); h.setLevel(4); break;
            case 3: h = new Hero(3, "H.Trưởng", 46, 12, 8, 4, 11, 3, 3, 1); h.setLevel(5); break;
            case 4: h = new Hero(4, "Bạn học", 36, 8, 8, 2, 10, 2, 3, 1); h.setLevel(3); break;
            default: h = new Hero(5, "Cảnh sát", 44, 8, 9, 4, 11, 2, 3, 1); h.setLevel(5); break;
        }
        return h;
    }

    private static int need(int lv) {
        return 12 + lv * lv * 5;
    }

    public boolean alive() {
        return hp > 0;
    }

    private void levelUp() {
        lv++;
        maxHp += gHp;
        maxMp += gMp;
        atk += gAtk;
        def += gDef;
        expNext = need(lv);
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

    public void write(DataOutputStream o) throws IOException {
        o.writeInt(lv); o.writeInt(exp); o.writeInt(expNext);
        o.writeInt(hp); o.writeInt(maxHp); o.writeInt(mp); o.writeInt(maxMp);
        o.writeInt(atk); o.writeInt(def);
    }

    public void read(DataInputStream i) throws IOException {
        lv = i.readInt(); exp = i.readInt(); expNext = i.readInt();
        hp = i.readInt(); maxHp = i.readInt(); mp = i.readInt(); maxMp = i.readInt();
        atk = i.readInt(); def = i.readInt();
    }
}
