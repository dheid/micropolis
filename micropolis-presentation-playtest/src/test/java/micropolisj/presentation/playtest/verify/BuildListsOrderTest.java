package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.nio.file.Path;
import micropolisj.presentation.client.score.online.ListRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The order of a list. */
class BuildListsOrderTest {

  private static final String LIST = Arrival.TEN_YEARS + "/all/everyone";

  @TempDir private Path directory;

  private Checker newChecker() {
    return new Checker(directory);
  }

  @Test
  void ordersPointsFromTheHighest() {
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 300));
    checker.accept(Arrival.of10Years(2, 700));

    assertThat(checker.build().rows(LIST, 1))
        .extracting(ListRow::rank, ListRow::value)
        .containsExactly(tuple(1, 700), tuple(2, 300));
  }

  @Test
  void ordersRacesFromTheShortest() {
    String race = "race-to-10-000/none/modern/medium";
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 700).withBoard(race));
    checker.accept(Arrival.of10Years(2, 300).withBoard(race));

    assertThat(checker.build().rows(race + "/all/everyone", 1))
        .extracting(ListRow::value)
        .containsExactly(300, 700);
  }

  @Test
  void ordersEqualValuesByTheEarlierSubmission() {
    Checker checker = newChecker();
    checker.accept(Arrival.of10Years(1, 500).withDay("2027-01-05"));
    checker.accept(Arrival.of10Years(2, 500).withDay("2027-01-04"));

    assertThat(checker.build().rows(LIST, 1))
        .extracting(ListRow::id)
        .containsExactly(idOf(2), idOf(1));
  }
}
