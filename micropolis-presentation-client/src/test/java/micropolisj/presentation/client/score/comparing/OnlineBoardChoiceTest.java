package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.RACE;
import static micropolisj.presentation.client.score.comparing.Comparing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The board of an online list. */
class OnlineBoardChoiceTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private static ScoreBoard aided(ScoreBoard board) {
    return new ScoreBoard(
        board.category(), board.subject(), board.mode(), board.level(), /* aided= */ true);
  }

  @Test
  void opensTheBoardWithoutAidsForOneWithAids() {
    OnlineModel model = comparing.model();
    model.open(aided(RACE));

    assertThat(model.getBoard()).isEqualTo(RACE);
  }

  @Test
  void saysThatResultsWithAidsAreNotOnline() {
    OnlineModel model = comparing.model();
    model.open(aided(TEN_YEARS));

    assertThat(model.view().aidsNote())
        .contains("Results with aids never go into the online lists.");
  }

  @Test
  void dropsTheSentenceAboutAidsWithTheNextChoice() {
    OnlineModel model = comparing.model();
    model.open(aided(TEN_YEARS));
    model.choose(OnlineFilter.MODE, 0);

    assertThat(model.view().aidsNote()).isEmpty();
  }

  @Test
  void offersTheMapOfThisWeek() {
    OnlineModel model = comparing.shown();
    model.choose(OnlineFilter.CATEGORY, model.view().choices().getFirst().options().size() - 1);

    assertThat(comparing.getReader().last().board())
        .isEqualTo(
            new ScoreBoard(
                ScoreCategory.WEEKLY, "2027-W01", GameMode.MODERN, 1, /* aided= */ false));
  }

  @Test
  void asksForTheChosenBoard() {
    OnlineModel model = comparing.shown();
    model.choose(OnlineFilter.CATEGORY, 3);

    assertThat(comparing.getReader().last().board().category())
        .isEqualTo(ScoreCategory.RACE_TO_10_000);
  }
}
