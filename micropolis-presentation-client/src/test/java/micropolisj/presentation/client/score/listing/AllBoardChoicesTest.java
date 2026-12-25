package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.CLASSIC_TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AllBoardChoicesTest {

  private static final ScoreBoard THIS_WEEK =
      new ScoreBoard(ScoreCategory.WEEKLY, "2027-W01", GameMode.MODERN, 1, /* aided= */ false);

  private final List<ScoreBoard> boards =
      AllBoardChoices.everyBoard(List.of(CLASSIC_TEN_YEARS), THIS_WEEK);

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void offersEveryCategoryWithoutAnyResult() {
    assertThat(boards).extracting(ScoreBoard::category).contains(ScoreCategory.values());
  }

  @Test
  void offersNoBoardWithAids() {
    assertThat(boards).noneMatch(ScoreBoard::aided);
  }

  @Test
  void offersAWeekOfTheLocalListToo() {
    ScoreBoard before =
        new ScoreBoard(ScoreCategory.WEEKLY, "2026-W52", GameMode.MODERN, 0, /* aided= */ true);

    assertThat(AllBoardChoices.everyBoard(List.of(before), THIS_WEEK))
        .filteredOn(board -> board.category() == ScoreCategory.WEEKLY)
        .extracting(ScoreBoard::subject)
        .containsExactlyInAnyOrder("2026-W52", "2027-W01");
  }

  @Test
  void leavesOutTheChoiceOfAids() {
    assertThat(AllBoardChoices.choices(boards, TEN_YEARS))
        .extracting(HighscoreChoice::filter)
        .containsExactly(ScoreFilter.CATEGORY, ScoreFilter.MODE, ScoreFilter.DIFFICULTY);
  }

  @Test
  void givesAWeekItsOwnDifficultyOnly() {
    assertThat(AllBoardChoices.choices(boards, THIS_WEEK).get(2).options())
        .containsExactly("Medium");
  }

  @Test
  void keepsModeAndDifficultyForAnotherCategory() {
    assertThat(AllBoardChoices.choose(boards, TEN_YEARS, ScoreFilter.CATEGORY, 1))
        .isEqualTo(
            new ScoreBoard(
                ScoreCategory.AFTER_25_YEARS, "", GameMode.MODERN, 1, /* aided= */ false));
  }
}
