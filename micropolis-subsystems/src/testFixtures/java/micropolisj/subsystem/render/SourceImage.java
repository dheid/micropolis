package micropolisj.subsystem.render;

import java.awt.Image;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import javax.imageio.ImageIO;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class SourceImage {
  @Getter private final Image image;

  /** The graphic of this name among the resources. */
  static SourceImage load(String fileName) {
    URL png = SourceImage.class.getResource("/game-images/tiles/" + fileName + ".png");
    return new SourceImage(read(png));
  }

  /** Reads a picture among the resources. */
  static Image read(URL png) {
    try {
      return ImageIO.read(png);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + png, e);
    }
  }
}
