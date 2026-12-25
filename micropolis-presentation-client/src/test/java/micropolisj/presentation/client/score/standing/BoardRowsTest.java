package micropolisj.presentation.client.score.standing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoardRowsTest {

  @ParameterizedTest
  @CsvSource({
    "1, 1, 1",
    "10, 9, 1 2 3 4 5 6 7 8 9 10",
    "11, 11, 1 2 3 . 9 10 11",
    "100, 1, 1 2 3",
    "100, 4, 1 2 3 4 5 6",
    "100, 5, 1 2 3 4 5 6 7",
    "100, 6, 1 2 3 4 5 6 7 8",
    "100, 7, 1 2 3 . 5 6 7 8 9",
    "100, 50, 1 2 3 . 48 49 50 51 52",
    "100, 99, 1 2 3 . 97 98 99 100",
    "100, 100, 1 2 3 . 98 99 100"
  })
  void showsTheFirstThreeAndTheNeighborsOfTheChosenOne(int count, int chosen, String rows) {
    assertThat(shown(BoardRows.around(count, chosen))).isEqualTo(rows);
  }

  @Test
  void refusesAPositionThatTheBoardDoesNotHave() {
    assertThatIllegalArgumentException().isThrownBy(() -> BoardRows.around(5, 6));
  }

  private static String shown(List<OptionalInt> rows) {
    return rows.stream()
        .map(row -> row.isPresent() ? String.valueOf(row.getAsInt()) : ".")
        .collect(Collectors.joining(" "));
  }
}
