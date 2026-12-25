package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.SCENARIO;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Locale;
import java.util.OptionalInt;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.score.ScoreBoard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What a lost scenario still tells. */
class ScenarioLossTest {

  private final Locale before = Locale.getDefault();

  private static final String SENTENCE =
      "Scenario: Tokyo: You finished with 350 points, 50 points fewer than your best win.";

  @TempDir private Path folder;

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private AnnouncerFixture lostTokyo() {
    AnnouncerFixture game = new AnnouncerFixture(folder);
    ScoreBoard board =
        new ScoreBoard(SCENARIO, Scenario.TOKYO.getKey(), GameMode.MODERN, 1, /* aided= */ false);
    game.keep(Results.entered(board, 400, OptionalInt.empty()), 1);
    game.lose(Scenario.TOKYO, 350);
    return game;
  }

  @Test
  void givesTheSentenceToTheDialog() {
    assertThat(lostTokyo().getAnnouncer().announceLoss().get()).isEqualTo(SENTENCE);
  }

  @Test
  void writesTheSentenceIntoTheMessages() {
    AnnouncerFixture game = lostTokyo();

    game.getAnnouncer().announceLoss();

    assertThat(game.getMessages().lines()).extracting(MessageLine::text).containsExactly(SENTENCE);
  }

  @Test
  void saysNothingForACityThatIsNoScenario() {
    AnnouncerFixture game = new AnnouncerFixture(folder);

    assertThat(game.getAnnouncer().announceLoss().get()).isEmpty();
  }
}
