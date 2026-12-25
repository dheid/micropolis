package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static micropolisj.presentation.client.score.reading.Boards.published;
import static micropolisj.presentation.client.score.reading.Boards.unpublished;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListGroup;
import micropolisj.presentation.client.score.online.ListSpan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OnlineBoardShareTest {

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void prepare() {
    boards = new Boards(folder);
  }

  @Test
  void givesNoShareForAListOfNineteen() {
    boards.getServer().publish(falling(19));

    assertThat(boards.standing(published(190, 1)).topPercent()).isNull();
  }

  @Test
  void givesAShareFromTwentyEntriesOn() {
    boards.getServer().publish(falling(20));

    assertThat(boards.standing(published(190, 2)).topPercent()).isEqualTo(10);
  }

  @Test
  void givesEqualValuesTheBestRankAmongThem() {
    boards.getServer().publish(900, 800, 800, 800, 700);

    assertThat(Boards.rows(boards.show(published(800, 4))))
        .containsExactly("1", "2", "2", "*2", "5");
  }

  @Test
  void placesAShorterRaceBetter() {
    ScoreBoard race =
        new ScoreBoard(ScoreCategory.RACE_TO_10_000, "", GameMode.MODERN, 1, /* aided= */ false);
    boards.getServer().publish("race-to-10-000/none/modern/medium/all/everyone", 50, 60, 70);

    boards
        .open()
        .show(
            new BoardRequest(race, ListSpan.ALL, ListGroup.everyone(), unpublished(65)),
            boards.getViews()::add);

    assertThat(boards.getViews().getLast().own())
        .isEqualTo(new OwnStanding(65, 3, 4, null, 6, /* listed= */ false));
  }

  @Test
  void givesAnEmptyListNoShare() {
    BoardView view = boards.show(unpublished(500));

    assertThat(view)
        .extracting(BoardView::known, BoardView::count, BoardView::own)
        .containsExactly(true, 0, new OwnStanding(500, 1, 1, null, null, /* listed= */ false));
  }

  @Test
  void takesTheShareFromTheSummaryWhileThePageIsMissing() {
    boards.getServer().publish(falling(250));
    boards.getServer().remove(FakeLists.FOLDER + "/page-2.json");

    assertThat(boards.standing(unpublished(1000)))
        .isEqualTo(new OwnStanding(1000, null, 251, 61, null, /* listed= */ false));
  }

  @Test
  void showsAPageFromAnotherRunAsItIs() {
    boards.getServer().publish(falling(5));
    boards.getServer().copy(FakeLists.FOLDER + "/summary.json", "kept");
    boards.getServer().publish(falling(250));
    boards.getServer().copy("kept", FakeLists.FOLDER + "/summary.json");

    assertThat(boards.standing(published(1510, 100)))
        .extracting(OwnStanding::place, OwnStanding::count)
        .containsExactly(100, 100);
  }
}
