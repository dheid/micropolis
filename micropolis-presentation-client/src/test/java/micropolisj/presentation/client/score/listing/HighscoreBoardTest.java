package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.CLASSIC_TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.RACE;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.TOKYO;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.score.ScoreBoard;
import org.junit.jupiter.api.Test;

/** The board of the local list, which the view of the online lists shares. */
class HighscoreBoardTest {

  private final HighscoreModel model =
      Results.shown(
          Results.withoutRun(),
          entry(TEN_YEARS, 1, 100, 3),
          entry(RACE, 2, 90, 2),
          entry(CLASSIC_TEN_YEARS, 3, 50, 1));

  @Test
  void tellsTheShownBoard() {
    assertThat(model.getBoard()).contains(TEN_YEARS);
  }

  @Test
  void showsAnotherBoardThatHasResults() {
    model.setBoard(RACE);

    assertThat(model.getBoard()).contains(RACE);
  }

  @Test
  void showsTheResultsWithAidsWhereThereAreNoOthers() {
    model.setBoard(
        new ScoreBoard(
            CLASSIC_TEN_YEARS.category(),
            "",
            CLASSIC_TEN_YEARS.mode(),
            CLASSIC_TEN_YEARS.level(),
            /* aided= */ false));

    assertThat(model.getBoard()).contains(CLASSIC_TEN_YEARS);
  }

  @Test
  void staysWhereTheOtherBoardHasNoResults() {
    model.setBoard(TOKYO);

    assertThat(model.getBoard()).contains(TEN_YEARS);
  }
}
