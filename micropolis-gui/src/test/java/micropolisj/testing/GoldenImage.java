package micropolisj.testing;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.imageio.ImageIO;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;

/**
 * An expected rendering, stored as {@code /rendering/<name>.png} in the test resources. A rendering
 * that differs in any pixel is written to {@code target/rendering} for inspection; if the change is
 * wanted, copy that file over the expected one.
 */
@NullMarked
@RequiredArgsConstructor
public final class GoldenImage {
  private static final Path ACTUAL_DIRECTORY = Path.of("target", "rendering");
  private final String name;

  /** Describes how the rendering differs from the expected image, empty if it does not. */
  public Optional<String> mismatch(BufferedImage actual) {
    return difference(actual).map(difference -> difference + ", see " + save(actual));
  }

  private Optional<String> difference(BufferedImage actual) {
    try (InputStream stream =
        GoldenImage.class.getResourceAsStream("/rendering/" + name + ".png")) {
      if (stream == null) {
        return Optional.of("No expected image for " + name);
      }
      return compare(ImageIO.read(stream), actual);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the expected image " + name, e);
    }
  }

  private static Optional<String> compare(BufferedImage expected, BufferedImage actual) {
    int width = expected.getWidth();
    int height = expected.getHeight();
    if (width != actual.getWidth() || height != actual.getHeight()) {
      return Optional.of(
          "Size is "
              + actual.getWidth()
              + "x"
              + actual.getHeight()
              + " instead of "
              + width
              + "x"
              + height);
    }
    int differing = 0;
    String first = "";
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        if (expected.getRGB(x, y) != actual.getRGB(x, y)) {
          if (differing == 0) {
            first = x + "," + y;
          }
          differing++;
        }
      }
    }
    return differing == 0
        ? Optional.empty()
        : Optional.of(differing + " pixels differ, the first at " + first);
  }

  private Path save(BufferedImage actual) {
    Path file = ACTUAL_DIRECTORY.resolve(name + ".png");
    try {
      Files.createDirectories(ACTUAL_DIRECTORY);
      ImageIO.write(actual, "png", file.toFile());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
    return file;
  }
}
