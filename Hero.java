import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Thành viên đội (Tuấn, Hoa): chỉ số, lên cấp, lưu/tải. */
public class Hero {
    public String name;
    public int lv = 1, exp = 0, expNext;
    public int hp, maxHp, mp, maxMp, atk, def;
    private int gHp, gMp, gAtk, gDef; // chỉ số tăng mỗi cấp

    public Hero(String name, int hp, int mp, int atk, int def, int gHp, int gMp, int gAtk, int gDef) {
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

    public static Hero tuan() {
        return new Hero("Tuấn", 30, 8, 6, 1, 12, 3, 3, 1);
    }

    public static Hero hoa() {
        return new Hero("Hoa", 28, 12, 5, 1, 9, 4, 2, 1);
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
