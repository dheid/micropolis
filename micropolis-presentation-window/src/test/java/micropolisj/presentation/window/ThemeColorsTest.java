package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Colors belong to the theme, so that a translation cannot change them. */
class ThemeColorsTest {
  private static final Pattern COLOR = Pattern.compile("#[0-9a-fA-F]{6}\\b|rgba?\\(");
  // the texts of the game are in the client module, the translations of Swing itself in the
  // subsystems
  private static final List<Path> BUNDLE_DIRECTORIES =
      List.of(
          Path.of("../micropolis-subsystems/src/main/resources/strings"),
          Path.of("../micropolis-presentation-client/src/main/resources/strings"));
  // the colors of the tool cursor belong to the map, which the themes leave alone
  private static final Pattern TOOL_CURSOR =
      Pattern.compile("^tool\\.[^=]+\\.(bgcolor|border)\\b.*");

  private static Stream<Path> bundles(Path directory) {
    try (Stream<Path> files = Files.list(directory)) {
      return files.toList().stream();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }

  private static Stream<String> lines(Path file) {
    try {
      return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
          .filter(line -> !line.startsWith("#"))
          .filter(line -> !TOOL_CURSOR.matcher(line).matches())
          .filter(line -> COLOR.matcher(line).find() || line.contains(".color"))
          .map(line -> file.getFileName() + ": " + line);
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }

  @Test
  void noBundleHoldsAColorOfTheInterface() {
    List<String> colors =
        BUNDLE_DIRECTORIES.stream()
            .flatMap(ThemeColorsTest::bundles)
            .flatMap(ThemeColorsTest::lines)
            .toList();

    assertThat(colors).isEmpty();
  }
}
