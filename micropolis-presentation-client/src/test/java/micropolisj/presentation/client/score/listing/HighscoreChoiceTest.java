package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.CLASSIC_TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.RACE;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.TOKYO;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static micropolisj.presentation.client.score.listing.Results.text;
import static micropolisj.presentation.client.score.listing.Results.withoutRun;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The choices above the list. */
class HighscoreChoiceTest {

  private static HighscoreModel model() {
    return shown(
        withoutRun(),
        entry(TEN_YEARS, 1, 500, 20),
        entry(CLASSIC_TEN_YEARS, 2, 400, 1),
        entry(RACE, 3, 90, 1),
        entry(TOKYO, 4, 700, 1));
  }

  private static HighscoreChoice choice(HighscoreModel model, ScoreFilter filter) {
    return model.view().choices().get(filter.compareTo(ScoreFilter.CATEGORY));
  }

  @Test
  void offersTheCategoriesWithResultsAndNamesTheScenario() {
    assertThat(choice(model(), ScoreFilter.CATEGORY).options())
        .containsExactly(
            text("highscore.category.AFTER_10_YEARS"),
            text("highscore.category.RACE_TO_10_000"),
            "Scenario: Tokyo");
  }

  @Test
  void offersOnlyTheModesOfTheCategory() {
    HighscoreModel model = model();

    model.choose(ScoreFilter.CATEGORY, 1);

    assertThat(choice(model, ScoreFilter.MODE).options())
        .containsExactly(text("menu.options.mode.modern"));
  }

  @Test
  void showsTheRowsOfTheChosenCategory() {
    HighscoreModel model = model();

    model.choose(ScoreFilter.CATEGORY, 2);

    assertThat(model.view().rows()).extracting(HighscoreRow::city).containsExactly("City 4");
  }

  @Test
  void takesDifficultyAndAidsAlongWhenTheModeChanges() {
    HighscoreModel model = model();

    model.choose(ScoreFilter.MODE, 0);

    assertThat(model.view().choices())
        .extracting(choice -> choice.options().get(choice.chosen()))
        .containsExactly(
            text("highscore.category.AFTER_10_YEARS"),
            text("menu.options.mode.classic"),
            text("menu.difficulty.2"),
            text("highscore.aids.with"));
  }

  @Test
  void tellsItsListenerOfAChoice() {
    HighscoreModel model = model();
    List<String> calls = new ArrayList<>();
    model.subscribe(() -> calls.add("changed"));

    model.choose(ScoreFilter.CATEGORY, 1);

    assertThat(calls).containsExactly("changed");
  }

  @Test
  void forgetsAListenerThatLeft() {
    HighscoreModel model = model();
    List<String> calls = new ArrayList<>();
    model.subscribe(() -> calls.add("changed")).run();

    model.choose(ScoreFilter.CATEGORY, 1);

    assertThat(calls).isEmpty();
  }
}
