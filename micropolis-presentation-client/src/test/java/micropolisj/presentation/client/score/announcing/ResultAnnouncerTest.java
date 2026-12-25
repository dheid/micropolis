package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import java.nio.file.Path;
import java.util.Locale;
import micropolisj.presentation.client.score.listing.HighscoreChoice;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the player gets to see of the results, and when. */
class ResultAnnouncerTest {

  private final Locale before = Locale.getDefault();

  @TempDir private Path folder;

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private AnnouncerFixture fixture() {
    return new AnnouncerFixture(folder);
  }

  @Test
  void saysNothingBeforeAllResultsOfTheMomentAreIn() {
    AnnouncerFixture game = fixture();

    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));

    assertThat(game.getBoard().isShown()).isFalse();
  }

  @Test
  void opensOneNoticeForTheResultsOfTheSameMoment() {
    AnnouncerFixture game = fixture();
    game.getAnnouncer().accept(game.kept(Results.first(RACE_TO_10_000, 96)));
    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));

    game.turn();

    assertThat(game.notice().detail())
        .contains("After 10 Years: 35 points.", "The next mark is 50,000 residents.");
  }

  @Test
  void rewordsTheNoticeInAnotherLanguage() {
    AnnouncerFixture game = fixture();
    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));
    game.turn();
    Locale.setDefault(Locale.GERMANY);

    game.getBoard().languageChanged();

    assertThat(game.notice().title()).isEqualTo("Erstes Ergebnis");
  }

  @Test
  void opensTheWindowOnTheBoardOfTheNotice() {
    AnnouncerFixture game = fixture();
    game.keep(Results.first(AFTER_10_YEARS, 90), 1);
    game.getAnnouncer().accept(game.kept(Results.first(RACE_TO_10_000, 96)));
    game.turn();

    game.getBoard().getButtonAction().run();
    game.turn();

    assertThat(game.getOpened())
        .singleElement()
        .extracting(HighscoreModel::view)
        .extracting(view -> view.choices().getFirst(), type(HighscoreChoice.class))
        .extracting(choice -> choice.options().get(choice.chosen()))
        .isEqualTo("Race to 10,000 Residents");
  }

  @Test
  void opensTheWindowWithItsListAtOnce() {
    AnnouncerFixture game = fixture();
    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));
    game.turn();

    game.getBoard().getButtonAction().run();

    assertThat(game.getOpened())
        .singleElement()
        .matches(model -> !model.view().reading(), "shows the list");
  }
}
