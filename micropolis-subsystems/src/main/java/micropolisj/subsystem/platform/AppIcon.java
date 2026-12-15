package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Image;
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
  private static final List<String> DIALOG_RESOURCES = List.of("", "-128", "-256");

  private AppIcon() {}

  public static List<Image> windowImages() {
    return WINDOW_RESOURCES.stream().map(AppIcon::load).toList();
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
