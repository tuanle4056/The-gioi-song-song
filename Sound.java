import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

/** Nhạc nền MIDI và tiếng động bằng nốt đơn. Máy không phát được thì im lặng. */
public class Sound {
    public static boolean on = true;
    private static Player player;
    private static int track = -1, pos, wait;
    private static int[] seq;
    private static final String[] FILE = {"/town.mid", "/battle.mid", "/boss.mid"};
    // 0 trúng đòn, 1 hồi máu, 2 lên cấp, 3 thắng, 4 dùng chiêu, 5 qua cổng
    private static final int[][] SFX = {
        {48, 41}, {72, 76, 79}, {60, 64, 67, 72, 76, 79, 84}, {67, 67, 72, 76, 72, 79}, {55, 62, 69, 76}, {76, 69}
    };

    public static void music(int n) {
        if (!on) n = -1;
        if (n == track) return;
        stop();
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

    public static void stop() {
        try {
            if (player != null) player.close();
        } catch (Exception e) {
        }
        player = null;
        track = -1;
    }

    public static void sfx(int id) {
        if (!on) return;
        seq = SFX[id];
        pos = 0;
        wait = 0;
    }

    public static void update(int dt) {
        if (seq == null) return;
        wait -= dt;
        if (wait > 0) return;
        if (pos >= seq.length) {
            seq = null;
            return;
        }
        try {
            Manager.playTone(seq[pos++], 90, 80);
        } catch (Exception e) {
            seq = null;
        }
        wait = 90;
    }
}
