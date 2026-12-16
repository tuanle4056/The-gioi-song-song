import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

public class Main extends MIDlet {
    private Game game;

    protected void startApp() {
        if (game == null) game = new Game(this);
        Display.getDisplay(this).setCurrent(game);
        game.start();
    }

    protected void pauseApp() {
        if (game != null) game.stop();
    }

    protected void destroyApp(boolean unconditional) {
        if (game != null) game.stop();
    }

    public void quit() {
        destroyApp(true);
        notifyDestroyed();
    }
}
