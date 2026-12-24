import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

/** Nhạc nền MIDI và tiếng động bằng nốt đơn. Máy không phát được thì im lặng. */
public class Sound {
    public static boolean on = true;
    private static Player player;
    private static int track = -1, pos;
    private static volatile int[] seq;
    private static final String[] FILE = {"/town.mid", "/battle.mid", "/boss.mid"};
    // 0 trúng đòn, 1 hồi máu, 2 lên cấp, 3 thắng, 4 dùng chiêu, 5 qua cổng
    private static final int[][] SFX = {
        {48, 41}, {72, 76, 79}, {60, 64, 67, 72, 76, 79, 84}, {67, 67, 72, 76, 72, 79}, {55, 62, 69, 76}, {76, 69}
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
                            Thread.sleep(45);
                        } catch (Exception e) {
                        }
                    }
                }
            };
            worker.start();
        }
    }

    private static void change(int n) {
        close();
        track = n;
        if (n < 0) return;
        try {
            player = Manager.createPlayer(Sound.class.getResourceAsStream(FILE[n]), "audio/midi");
            player.realize();
            player.setLoopCount(-1);
            VolumeControl v = (VolumeControl) player.getControl("VolumeControl");
            if (v != null) v.setLevel(55);
            player.start();
        } catch (Exception e) {
            player = null;
        }
    }

    private static void close() {
        try {
            if (player != null) player.close();
        } catch (Exception e) {
        }
        player = null;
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
