package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Locale;
import java.util.OptionalInt;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreBoard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The news that a run reached the target of a challenge. */
class ChallengeNoticeTest {

  private static final String REACHED = "Challenge Reached";

  private final Locale before = Locale.getDefault();

  @TempDir private Path folder;

  private AnnouncerFixture game;

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
    game = new AnnouncerFixture(folder);
    game.challenge(new ChallengeTarget(7, AFTER_10_YEARS, 30_000, /* told= */ false));
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static void reach(AnnouncerFixture played, int value) {
    played.announce(Results.after(AFTER_10_YEARS, value, 40_000));
  }

  @Test
  void tellsWhatWasReachedAndWhatTheTargetWas() {
    reach(game, 35_000);

    assertThat(game.notice())
        .extracting(Notice::title, Notice::detail)
        .containsExactly(REACHED, "You reached 35,000 points. The target was 30,000 points.");
  }

  @Test
  void writesALineIntoTheMessages() {
    reach(game, 30_000);

    assertThat(game.lines())
        .anyMatch(line -> line.startsWith(REACHED) && line.contains("After 10 Years"));
  }

  @Test
  void saysNothingOfAWorseResult() {
    reach(game, 29_999);

    assertThat(game.lines()).noneMatch(line -> line.startsWith(REACHED));
  }

  @Test
  void tellsItOnce() {
    reach(game, 31_000);

    reach(game, 32_000);

    assertThat(game.lines()).filteredOn(line -> line.startsWith(REACHED)).hasSize(1);
  }

  @Test
  void doesNotTellItAgainAfterARestart() {
    reach(game, 31_000);
    AnnouncerFixture restarted = new AnnouncerFixture(folder);

    reach(restarted, 32_000);

    assertThat(restarted.lines()).noneMatch(line -> line.startsWith(REACHED));
  }

  @Test
  void isNotReachedByARunWithAnAid() {
    ScoreBoard aided = new ScoreBoard(AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ true);

    game.announce(Results.entered(aided, 35_000, OptionalInt.empty()));

    assertThat(game.lines()).noneMatch(line -> line.startsWith(REACHED));
  }
}
