package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static micropolisj.presentation.client.score.listing.Results.withoutRun;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;

/** The boards of the maps of the week. */
class HighscoreWeeksTest {

  private static ScoreBoard week(String week) {
    return new ScoreBoard(ScoreCategory.WEEKLY, week, GameMode.MODERN, 1, /* aided= */ false);
  }

  @Test
  void offersTheWeeksPlayedNewestFirst() {
    HighscoreModel model =
        shown(
            withoutRun(),
            entry(week("2026-W52"), 1, 500, 1),
            entry(week("2027-W03"), 2, 500, 2),
            entry(week("2027-W01"), 3, 500, 3));

    assertThat(model.view().choices().getFirst().options())
        .containsExactly(
            "Map of the Week: Week 3 of 2027",
            "Map of the Week: Week 1 of 2027",
            "Map of the Week: Week 52 of 2026");
  }
}
