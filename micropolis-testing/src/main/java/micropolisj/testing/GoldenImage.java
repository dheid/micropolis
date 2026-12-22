package micropolisj.testing;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.imageio.ImageIO;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;

/**
 * An expected rendering, stored as {@code /rendering/<name>.png} in the test resources. A rendering
 * that differs in any pixel (see {@link #blended} for the one exception) is written to {@code
 * build/rendering} for inspection; if the change is wanted, copy that file over the expected one.
 */
@NullMarked
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class GoldenImage {
  private static final Path ACTUAL_DIRECTORY = Path.of("build", "rendering");
  private static final int CHANNELS = 4;
  private static final int CHANNEL_BITS = 8;
  private static final int CHANNEL_MASK = 0xff;
  private final String name;
  private final int tolerance;

  public GoldenImage(String name) {
    this(name, 0);
  }

  /**
   * A picture with translucent layers. Skia rounds the last bit of a blend differently on ARM and
   * x86, so each color channel may differ by two.
   */
  public static GoldenImage blended(String name) {
    return new GoldenImage(name, 2);
  }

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

  private Optional<String> compare(BufferedImage expected, BufferedImage actual) {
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
    int largest = 0;
    String first = "";
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        int difference = largestDifference(expected.getRGB(x, y), actual.getRGB(x, y));
        if (difference > tolerance) {
          largest = Math.max(largest, difference);
          if (differing == 0) {
            first = x + "," + y;
          }
          differing++;
        }
      }
    }
    return differing == 0
        ? Optional.empty()
        : Optional.of(
            differing + " pixels differ, the first at " + first + ", by up to " + largest);
  }

  private static int largestDifference(int expected, int actual) {
    int largest = 0;
    for (int channel = 0; channel < CHANNELS; channel++) {
      int shift = channel * CHANNEL_BITS;
      largest =
          Math.max(
              largest,
              Math.abs((expected >>> shift & CHANNEL_MASK) - (actual >>> shift & CHANNEL_MASK)));
    }
    return largest;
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
