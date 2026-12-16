import java.util.Random;

/** Tiện ích. CLDC 1.1 không có Random.nextInt(int) nên tự viết. */
public class U {
    public static final Random R = new Random();

    public static int rnd(int n) {
        return (R.nextInt() & 0x7fffffff) % n;
    }

    public static int rnd(Random r, int n) {
        return (r.nextInt() & 0x7fffffff) % n;
    }
}
