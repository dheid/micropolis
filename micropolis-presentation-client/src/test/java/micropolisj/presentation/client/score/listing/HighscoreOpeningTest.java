package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.CLASSIC_TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.RACE;
import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.TOKYO;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.playingTokyo;
import static micropolisj.presentation.client.score.listing.Results.scores;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static micropolisj.presentation.client.score.listing.Results.withoutRun;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The board and the row the window opens with. */
class HighscoreOpeningTest {

  private static String cities(HighscoreModel model) {
    return String.join(",", model.view().rows().stream().map(HighscoreRow::city).toList());
  }

  @Test
  void isReadingUntilTheListArrives() {
    HighscoreModel model = new HighscoreModel(withoutRun(), Optional.empty());

    assertThat(model.view().reading()).isTrue();
  }

  @Test
  void opensOnTheBoardOfTheResultOfThisCity() {
    HighscoreModel model = shown(founded(5), entry(RACE, 5, 90, 1), entry(TEN_YEARS, 6, 500, 20));

    assertThat(cities(model)).isEqualTo("City 5");
  }

  @Test
  void opensOnABoardLikeThisCityWhileItHasNoResult() {
    HighscoreModel model =
        shown(founded(5), entry(TEN_YEARS, 1, 500, 1), entry(CLASSIC_TEN_YEARS, 2, 500, 20));

    assertThat(cities(model)).isEqualTo("City 1");
  }

  @Test
  void opensOnTheScenarioBeingPlayed() {
    HighscoreModel model =
        shown(playingTokyo(5), entry(TOKYO, 1, 500, 1), entry(TEN_YEARS, 2, 500, 20));

    assertThat(cities(model)).isEqualTo("City 1");
  }

  @Test
  void opensOnTheBoardOfTheLatestResultOtherwise() {
    HighscoreModel model = shown(withoutRun(), entry(TEN_YEARS, 1, 500, 1), entry(RACE, 2, 90, 20));

    assertThat(cities(model)).isEqualTo("City 2");
  }

  @Test
  void opensOnTheBoardThatIsAskedFor() {
    HighscoreModel model = new HighscoreModel(founded(5), Optional.of(RACE));

    model.show(scores(entry(TEN_YEARS, 5, 500, 1), entry(RACE, 2, 90, 20)));

    assertThat(cities(model)).isEqualTo("City 2");
  }

  @Test
  void marksTheRowOfThisCity() {
    HighscoreModel model =
        shown(founded(5), entry(TEN_YEARS, 1, 900, 1), entry(TEN_YEARS, 5, 500, 2));

    assertThat(model.view().selected()).isEqualTo(1);
  }

  @Test
  void showsNoChoiceForAnEmptyList() {
    HighscoreModel model = shown(founded(5));

    assertThat(model.view().choices()).isEmpty();
  }
}
