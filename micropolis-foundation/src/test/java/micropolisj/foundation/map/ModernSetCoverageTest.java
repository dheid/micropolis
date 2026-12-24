package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.awt.Dimension;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.junit.jupiter.api.Test;

/**
 * Keeps track of the pictures that the modern set still lacks and keeps those it has in a usable
 * size and with a recorded source.
 */
class ModernSetCoverageTest {
  private static final Path IMAGES = Path.of("src/main/resources/game-images");
  private static final Path MODERN = IMAGES.resolve("modern");
  private static final Path MISSING_LIST = Path.of("src/test/resources/modern-set-missing.txt");
  private static final String ICONS = "icons/";
  private static final String TILES = "tiles/";
  private static final String HEIGHTS = "heights/";

  @Test
  void listsEveryClassicPictureWithoutAModernOneAndEveryModernTileWithoutHeights()
      throws IOException {
    Set<String> missing = missingPictures().collect(ImmutableSet.toImmutableSet());
    List<String> listed = Files.readAllLines(MISSING_LIST);
    Set<String> lines = ImmutableSet.copyOf(listed);

    assertThat(listed)
        .as(
            "%s: remove %s, add %s",
            MISSING_LIST, Sets.difference(lines, missing), Sets.difference(missing, lines))
        .containsExactlyElementsOf(missing);
  }

  @Test
  void drawsTilesHeightsAndSpritesTwiceAsLargeAsTheClassicOnesAndIconsAsLarge() {
    assertThat(picturesBelow(MODERN).stream().filter(name -> !hasUsableSize(name)))
        .as("modern pictures of a wrong size or without a classic picture")
        .isEmpty();
  }

  @Test
  void namesTheSourceOfEveryModernPicture() throws IOException {
    List<String> sourced =
        Files.readAllLines(IMAGES.resolve("SOURCES.md")).stream()
            .filter(line -> line.startsWith("|"))
            .map(line -> line.split("\\|", -1)[1].strip())
            .toList();

    assertThat(
            picturesBelow(MODERN).stream()
                .map(name -> "modern/" + name)
                .filter(path -> !sourced.contains(path)))
        .as("modern pictures without a row in SOURCES.md")
        .isEmpty();
  }

  private static Stream<String> missingPictures() {
    Stream<String> drawn =
        Stream.of("tiles", "sprites", "icons")
            .flatMap(
                kind -> picturesBelow(IMAGES.resolve(kind)).stream().map(name -> kind + "/" + name))
            .filter(name -> !name.startsWith(ICONS) || name.startsWith(ICONS + "ic"));
    // the light of the shapes takes the height of the tile where a sheet has no height picture
    Stream<String> heights = picturesBelow(MODERN.resolve("tiles")).stream().map(HEIGHTS::concat);
    return Stream.concat(drawn, heights)
        .filter(name -> Files.notExists(MODERN.resolve(name)))
        .sorted();
  }

  private static boolean hasUsableSize(String name) {
    Path classic = IMAGES.resolve(name.replace(HEIGHTS, TILES));
    if (Files.notExists(classic)) {
      return false;
    }
    Dimension size = sizeOf(classic);
    int factor = name.startsWith(ICONS) ? 1 : 2;
    return sizeOf(MODERN.resolve(name))
        .equals(new Dimension(factor * size.width, factor * size.height));
  }

  private static List<String> picturesBelow(Path folder) {
    if (Files.notExists(folder)) {
      return ImmutableList.of();
    }
    try (Stream<Path> files = Files.walk(folder)) {
      return files
          .filter(file -> file.toString().endsWith(".png"))
          .map(file -> folder.relativize(file).toString().replace('\\', '/'))
          .sorted()
          .collect(ImmutableList.toImmutableList());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static Dimension sizeOf(Path picture) {
    try (ImageInputStream stream = ImageIO.createImageInputStream(picture.toFile())) {
      Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
      ImageReader reader = readers.next();
      try {
        reader.setInput(stream);
        return new Dimension(reader.getWidth(0), reader.getHeight(0));
      } finally {
        reader.dispose();
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + picture, e);
    }
  }
}
