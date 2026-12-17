import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the packaged game, prints the time from its main method to the New City dialog (without
 * the start of the JVM) and, given a file prefix, the window sizes and pictures {@code
 * <prefix>-dialog.png} and {@code <prefix>-main.png}. Needs a display; see docs/PERFORMANCE.md.
 *
 * <pre>java -cp build/libs/micropolis-VERSION.jar tools/GameProbe.java [prefix]</pre>
 */
public class GameProbe {
  private static final int POLL_MILLIS = 5;
  private static final int SETTLE_MILLIS = 2000;

  public static void main(String[] args) throws Exception {
    long start = System.nanoTime();
    isolateSettings();
    Method game = Class.forName("micropolisj.Micropolis").getDeclaredMethod("main", String[].class);
    game.setAccessible(true);
    game.invoke(null, (Object) new String[0]);
    JDialog dialog = awaitDialog();
    System.out.println("startup ms: " + Duration.ofNanos(System.nanoTime() - start).toMillis());
    if (args.length > 0) {
      System.out.println("look and feel: " + UIManager.getLookAndFeel().getName());
      for (Window window : showingWindows()) {
        System.out.println(window.getClass().getSimpleName() + ": " + window.getSize());
      }
      capture(args[0] + "-dialog.png");
      SwingUtilities.invokeAndWait(dialog::dispose);
      capture(args[0] + "-main.png");
    }
    System.exit(0);
  }

  // the settings of the player stay untouched; Java honors this for preferences on Linux only
  private static void isolateSettings() throws IOException {
    // the same directory every time, so that Java builds its font cache only once
    Path home = Path.of(System.getProperty("java.io.tmpdir"), "micropolis-probe");
    Files.createDirectories(home);
    System.setProperty("user.home", home.toString());
    System.setProperty("java.util.prefs.userRoot", home.toString());
  }

  private static JDialog awaitDialog() throws Exception {
    List<JDialog> dialogs = new ArrayList<>();
    while (dialogs.isEmpty()) {
      Thread.sleep(POLL_MILLIS);
      SwingUtilities.invokeAndWait(() -> {
        for (Window window : showingWindows()) {
          if (window instanceof JDialog dialog) {
            dialogs.add(dialog);
          }
        }
      });
    }
    return dialogs.get(0);
  }

  private static List<Window> showingWindows() {
    return List.of(Window.getWindows()).stream().filter(Window::isShowing).toList();
  }

  private static void capture(String file) throws Exception {
    Thread.sleep(SETTLE_MILLIS);
    Rectangle area = null;
    for (Window window : showingWindows()) {
      area = area == null ? window.getBounds() : area.union(window.getBounds());
    }
    ImageIO.write(new Robot().createScreenCapture(area), "png", new File(file));
  }
}
