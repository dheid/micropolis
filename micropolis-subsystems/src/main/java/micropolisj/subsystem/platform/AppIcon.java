package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Image;
import java.awt.Taskbar;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** The application icon in the sizes windows and dialogs ask for. */
public final class AppIcon {

  private static final List<String> WINDOW_RESOURCES =
      List.of("-16", "-24", "-32", "-48", "", "-128", "-256");
  private static final String TASKBAR_RESOURCE = "-256";
  private static final List<String> DIALOG_RESOURCES = List.of("", "-128", "-256");

  private AppIcon() {}

  public static List<Image> windowImages() {
    return WINDOW_RESOURCES.stream().map(AppIcon::load).toList();
  }

  /** The largest image, which the system scales down for the Dock or the taskbar. */
  public static Image taskbarImage() {
    return load(TASKBAR_RESOURCE);
  }

  /**
   * Shows the icon in the macOS Dock (and where the system supports it, the taskbar); a window icon
   * alone leaves the Dock with the Java icon when the game starts with {@code java -jar}.
   */
  public static void installTaskbarIcon() {
    if (!Taskbar.isTaskbarSupported()) {
      return;
    }
    Taskbar taskbar = Taskbar.getTaskbar();
    if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
      taskbar.setIconImage(taskbarImage());
    }
  }

  public static ImageIcon dialogIcon() {
    return new ImageIcon(
        new BaseMultiResolutionImage(
            DIALOG_RESOURCES.stream().map(AppIcon::load).toArray(Image[]::new)));
  }

  private static Image load(String suffix) {
    String name = "/micropolism" + suffix + ".png";
    try (InputStream in = AppIcon.class.getResourceAsStream(name)) {
      BufferedImage image = ImageIO.read(checkNotNull(in, name));
      return checkNotNull(image, name);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read icon " + name, e);
    }
  }
}
