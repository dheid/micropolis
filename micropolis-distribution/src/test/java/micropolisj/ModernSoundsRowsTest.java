package micropolisj;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** What the check of the sources finds in a table. */
class ModernSoundsRowsTest {
  private static final String HEAD =
      """
      # Sources

      | File | Script | Function | Author | Licence |
      |------|--------|----------|--------|---------|
      """;
  private static final String HAMMER =
      "| `hammer.wav` | `effects/building.py` | `hammer` | Maintainers | GPL-3.0 |\n";
  private static final Set<String> FILES = Set.of("hammer.wav");

  private static List<String> problems(Set<String> files, String rows) {
    return ModernSoundsSources.problems(files, HEAD + rows, "effects/building.py"::equals);
  }

  @Test
  void acceptsAFileWithACompleteRow() {
    assertThat(problems(FILES, HAMMER)).isEmpty();
  }

  @Test
  void reportsAFileWithoutARow() {
    assertThat(problems(FILES, "")).containsExactly("hammer.wav has no row");
  }

  @Test
  void reportsARowWithoutAFile() {
    assertThat(problems(Set.of(), HAMMER)).containsExactly("hammer.wav has a row but no file");
  }

  @Test
  void reportsAScriptThatDoesNotExist() {
    assertThat(problems(FILES, HAMMER.replace("building", "lost")))
        .containsExactly("hammer.wav names a script that does not exist: effects/lost.py");
  }

  @Test
  void reportsARowWithAnEmptyCell() {
    assertThat(problems(FILES, HAMMER.replace("Maintainers", "")))
        .containsExactly("The row of hammer.wav is incomplete");
  }
}
