import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

/** Nhạc nền MIDI và tiếng động bằng nốt đơn. Máy không phát được thì im lặng. */
public class Sound {
    public static boolean on = true;
    private static Player player;
    private static int track = -1, pos;
    private static volatile int[] seq;
    private static final String[] FILE = {"/town.mp3", "/battle.mid", "/boss.mid"};
    // 0 trúng đòn, 1 hồi máu, 2 lên cấp, 3 thắng, 4 dùng chiêu, 5 qua cổng
    private static final int[][] SFX = {
        {48, 41}, {72, 76, 79}, {67, 76, 84}, {67, 72, 79}, {55, 62, 69, 76}, {76, 69},
        // 6: còi xe tải rồi tiếng phanh rít
        {60,60,60,60,60,60,60,60,58,58,58,58,58,58,58,58,100,99,98,97,96,95,94,93}
    };

    public static boolean fx = true;
    private static volatile int want = -1;
    private static Thread worker;

    // Luồng vẽ chỉ ghi yêu cầu; việc phát âm thanh chạy ở luồng riêng để không khựng hình.
    public static void music(int n) {
        want = on ? n : -1;
        if (worker == null) {
            worker = new Thread() {
                public void run() {
                    while (true) {
                        try {
                            if (want != track) change(want);
                            tone();
                            Thread.sleep(seq != null ? 110 : 45);
                        } catch (Exception e) {
                        }
                    }
                }
            };
            worker.start();
        }
    }

    private static final Player[] cache = new Player[3];

    private static void change(int n) {
        try {
            if (player != null) player.stop();
        } catch (Exception e) {
        }
        player = null;
        track = n;
        if (n < 0) return;
        try {
            if (cache[n] == null) {
                Player p = Manager.createPlayer(Sound.class.getResourceAsStream(FILE[n]),
                        FILE[n].endsWith(".mp3") ? "audio/mpeg" : "audio/midi");
                p.realize();
                p.prefetch();
                p.setLoopCount(-1);
                VolumeControl v = (VolumeControl) p.getControl("VolumeControl");
                if (v != null) v.setLevel(55);
                cache[n] = p;
            }
            player = cache[n];
            player.start();
        } catch (Exception e) {
            player = null;
        }
    }

    /** Bỏ các nốt tiếng động còn đang chờ phát. */
    public static void hush() {
        seq = null;
    }

    public static void stop() {
        want = -1;
        seq = null;
    }

    public static void sfx(int id) {
        if (!fx) return;
        pos = 0;
        seq = SFX[id];
    }

    private static void tone() {
        int[] s = seq;
        if (s == null) return;
        if (pos >= s.length) {
            seq = null;
            return;
        }
        try {
            Manager.playTone(s[pos++], 80, 80);
        } catch (Exception e) {
            seq = null;
        }
    }
}
