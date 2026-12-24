package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The creators of mods read the values in a list, which has to name what the engine knows. */
class TunableListTest {
  private static final Path LIST = Path.of("..", "docs", "MODS.md");

  /** A row of the table: the key in code style, the default and the range. */
  private static final Pattern ROW =
      Pattern.compile("(?m)^\\| `(\\w+\\.\\w+)` +\\| +([\\d,]+) +\\| +([\\d,]+) to ([\\d,]+) +\\|");

  @Test
  void theDocumentListsEveryValueWithItsDefaultAndRange() throws IOException {
    List<List<String>> listed =
        ROW.matcher(Files.readString(LIST)).results().map(TunableListTest::rowOf).toList();

    assertThat(listed)
        .containsExactlyElementsOf(
            Arrays.stream(Tunable.values()).map(TunableListTest::rowOf).toList());
  }

  private static List<String> rowOf(MatchResult row) {
    return Stream.of(row.group(1), row.group(2), row.group(3), row.group(4))
        .map(cell -> cell.replace(",", ""))
        .toList();
  }

  private static List<String> rowOf(Tunable value) {
    return List.of(
        value.getKey(),
        String.valueOf(value.getDefaultValue()),
        String.valueOf(value.getMinimum()),
        String.valueOf(value.getMaximum()));
  }
}
