#!/bin/sh
# Build RPG.jar cho J2ME (chạy tự động trên GitHub Actions với JDK 8)
set -e
rm -rf build
mkdir -p build/stubs_src build/stubs build/classes
S=build/stubs_src
cat > $S/Manager.java <<'STUB'
package javax.microedition.media;
public final class Manager {
    public static Player createPlayer(java.io.InputStream in, String type) throws java.io.IOException, MediaException { return null; }
    public static void playTone(int n, int d, int v) throws MediaException {}
}
STUB
cat > $S/MediaException.java <<'STUB'
package javax.microedition.media;
public class MediaException extends Exception {}
STUB
cat > $S/Player.java <<'STUB'
package javax.microedition.media;
public interface Player {
    void realize() throws MediaException;
    void start() throws MediaException;
    void stop() throws MediaException;
    void prefetch() throws MediaException;
    void close();
    void setLoopCount(int n);
    Control getControl(String t);
}
STUB
cat > $S/Control.java <<'STUB'
package javax.microedition.media;
public interface Control {}
STUB
cat > $S/VolumeControl.java <<'STUB'
package javax.microedition.media.control;
public interface VolumeControl extends javax.microedition.media.Control {
    int setLevel(int l);
}
STUB

# --- Thư viện MIDP "giả" chỉ dùng để biên dịch (không đóng gói vào jar) ---
cat > $S/MIDlet.java <<'STUB'
package javax.microedition.midlet;
public abstract class MIDlet {
    protected abstract void startApp();
    protected abstract void pauseApp();
    protected abstract void destroyApp(boolean u);
    public final void notifyDestroyed() {}
}
STUB
cat > $S/Displayable.java <<'STUB'
package javax.microedition.lcdui;
public abstract class Displayable {
    public int getWidth() { return 0; }
    public int getHeight() { return 0; }
    protected void sizeChanged(int w, int h) {}
}
STUB
cat > $S/Display.java <<'STUB'
package javax.microedition.lcdui;
import javax.microedition.midlet.MIDlet;
public class Display {
    public static Display getDisplay(MIDlet m) { return null; }
    public void setCurrent(Displayable d) {}
}
STUB
cat > $S/Canvas.java <<'STUB'
package javax.microedition.lcdui;
public abstract class Canvas extends Displayable {
    public static final int UP = 1, LEFT = 2, RIGHT = 5, DOWN = 6, FIRE = 8;
    protected Canvas() {}
    public int getGameAction(int k) { return 0; }
    public void setFullScreenMode(boolean b) {}
    protected void keyPressed(int k) {}
    protected void keyReleased(int k) {}
    protected void hideNotify() {}
    protected abstract void paint(Graphics g);
}
STUB
cat > $S/Font.java <<'STUB'
package javax.microedition.lcdui;
public class Font {
    public static final int FACE_PROPORTIONAL = 64, STYLE_PLAIN = 0, STYLE_BOLD = 1, SIZE_SMALL = 8, SIZE_LARGE = 16;
    public static Font getFont(int a, int b, int c) { return null; }
    public int stringWidth(String s) { return 0; }
    public int getHeight() { return 0; }
}
STUB
cat > $S/Image.java <<'STUB'
package javax.microedition.lcdui;
public class Image {
    public static Image createImage(byte[] d, int o, int l) { return null; }
    public static Image createImage(int w, int h) { return null; }
    public Graphics getGraphics() { return null; }
    public void getRGB(int[] p, int o, int s, int x, int y, int w, int h) {}
  public static Image createImage(String name) throws java.io.IOException { return null; }
    public static Image createRGBImage(int[] rgb, int w, int h, boolean alpha) { return null; }
    public int getWidth() { return 0; }
    public int getHeight() { return 0; }
}
STUB
cat > $S/Graphics.java <<'STUB'
package javax.microedition.lcdui;
public class Graphics {
    public void fillRoundRect(int x, int y, int w, int h, int a, int b) {}
    public void drawRoundRect(int x, int y, int w, int h, int a, int b) {}
    public int getClipWidth() { return 0; }
    public void drawRGB(int[] p, int o, int s, int x, int y, int w, int h, boolean a) {}
    public static final int HCENTER = 1, VCENTER = 2, LEFT = 4, RIGHT = 8, TOP = 16, BOTTOM = 32, BASELINE = 64;
    public void setColor(int c) {}
    public void setFont(Font f) {}
    public void drawArc(int x, int y, int w, int h, int a, int b) {}
    public void translate(int x, int y) {}
    public void fillRect(int x, int y, int w, int h) {}
    public void drawRect(int x, int y, int w, int h) {}
    public void drawLine(int a, int b, int c, int d) {}
    public void fillArc(int a, int b, int c, int d, int e, int f) {}
    public void fillTriangle(int a, int b, int c, int d, int e, int f) {}
    public void drawImage(Image im, int x, int y, int anchor) {}
    public void drawString(String s, int x, int y, int anchor) {}
}
STUB
cat > $S/GameCanvas.java <<'STUB'
package javax.microedition.lcdui.game;
import javax.microedition.lcdui.*;
public abstract class GameCanvas extends Canvas {
    protected GameCanvas(boolean s) {}
    protected Graphics getGraphics() { return null; }
    public void flushGraphics() {}
    public void paint(Graphics g) {}
}
STUB
cat > $S/RecordStoreException.java <<'STUB'
package javax.microedition.rms;
public class RecordStoreException extends Exception {}
STUB
cat > $S/RecordStore.java <<'STUB'
package javax.microedition.rms;
public class RecordStore {
    public static RecordStore openRecordStore(String n, boolean c) throws RecordStoreException { return null; }
    public static void deleteRecordStore(String n) throws RecordStoreException {}
    public int getNumRecords() throws RecordStoreException { return 0; }
    public void closeRecordStore() throws RecordStoreException {}
    public int addRecord(byte[] b, int o, int l) throws RecordStoreException { return 1; }
    public void setRecord(int id, byte[] b, int o, int l) throws RecordStoreException {}
    public byte[] getRecord(int id) throws RecordStoreException { return null; }
}
STUB

# --- Biên dịch (kiểu Java 1.3 cho J2ME; nếu JDK không hỗ trợ thì dùng 1.5) ---
javac -encoding UTF-8 -source 1.3 -target 1.1 -d build/stubs $S/*.java \
  || javac -encoding UTF-8 -source 1.5 -target 1.5 -d build/stubs $S/*.java
jar cf build/stubs.jar -C build/stubs .
javac -encoding UTF-8 -source 1.3 -target 1.1 -cp build/stubs.jar -d build/classes ./*.java \
  || javac -encoding UTF-8 -source 1.5 -target 1.5 -cp build/stubs.jar -d build/classes ./*.java
cp icon.png avatar.png scenes.dat town.mp3 town.mid battle.mid boss.mid build/classes/
jar cfm build/in.jar MANIFEST.MF -C build/classes .

# --- Preverify (bắt buộc với J2ME) bằng ProGuard ---
# Lưu ý: đường dẫn trong file .pro tính theo thư mục chứa file .pro (tức build/)
cat > build/proguard.pro <<'PRO'
-injars in.jar
-outjars RPG.jar
-libraryjars <java.home>/lib/rt.jar
-libraryjars stubs.jar
-microedition
-dontshrink
-dontoptimize
-dontobfuscate
-ignorewarnings
-dontnote **
-keep public class Main
PRO
java -cp proguard-base.jar proguard.ProGuard @build/proguard.pro

SIZE=$(wc -c < build/RPG.jar | tr -d ' ')
sed "s/@SIZE@/$SIZE/" game.jad > build/RPG.jad
echo "Xong: build/RPG.jar ($SIZE bytes) + build/RPG.jad"
