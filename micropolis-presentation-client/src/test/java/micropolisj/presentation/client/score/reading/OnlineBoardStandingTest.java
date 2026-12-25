package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static micropolisj.presentation.client.score.reading.Boards.published;
import static micropolisj.presentation.client.score.reading.Boards.unpublished;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OnlineBoardStandingTest {

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void publish() {
    boards = new Boards(folder);
    boards.getServer().publish(falling(250));
  }

  private OwnStanding standing(OwnResult own) {
    return boards.standing(own);
  }

  @Test
  void placesAValueBetweenTwoPages() {
    // rank 100 has 1510 and rank 101 has 1500
    assertThat(standing(unpublished(1505)))
        .isEqualTo(new OwnStanding(1505, 101, 251, 41, 6, /* listed= */ false));
  }

  @Test
  void placesTheBestValueFirst() {
    assertThat(standing(unpublished(9999)))
        .isEqualTo(new OwnStanding(9999, 1, 251, 1, null, /* listed= */ false));
  }

  @Test
  void placesTheWorstValueLast() {
    assertThat(standing(unpublished(0)))
        .isEqualTo(new OwnStanding(0, 251, 251, 100, 11, /* listed= */ false));
  }

  @Test
  void findsAPublishedResultByItsId() {
    assertThat(standing(published(510, 200)))
        .isEqualTo(new OwnStanding(510, 200, 250, 80, 11, /* listed= */ true));
  }

  @Test
  void showsTheThreeBestAndTheNeighborsOfAResultOnALaterPage() {
    assertThat(Boards.rows(boards.show(published(510, 200))))
        .containsExactly("1", "2", "3", "…", "198", "199", "*200", "201", "202");
  }

  @Test
  void showsAResultThatIsNotInTheListAtItsPlaceWithoutARank() {
    assertThat(Boards.rows(boards.show(unpublished(2455))))
        .containsExactly("1", "2", "3", "4", "5", "*-", "6", "7");
  }

  @Test
  void asksOnlyForTheSummaryTheFirstPageAndThePageOfTheValue() {
    boards.show(unpublished(1000));

    assertThat(boards.getServer().getAsked())
        .containsExactly(
            FakeLists.FOLDER + "/summary.json",
            FakeLists.FOLDER + "/page-1.json",
            FakeLists.FOLDER + "/page-2.json");
  }

  @Test
  void showsTheThreeBestWithoutAnOwnResult() {
    assertThat(Boards.rows(boards.show(null))).containsExactly("1", "2", "3");
  }
}
