package micropolisj.presentation.client.score.announcing;

import static micropolisj.presentation.client.score.ScoreCategory.AFTER_10_YEARS;
import static micropolisj.presentation.client.score.ScoreCategory.RACE_TO_10_000;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Locale;
import micropolisj.presentation.client.notification.MessageLine;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The lines that the results leave in the messages. */
class ResultLinesTest {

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
  void writesALineForEachResult() {
    AnnouncerFixture game = fixture();
    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));
    game.getAnnouncer().accept(game.kept(Results.first(RACE_TO_10_000, 96)));

    game.turn();

    assertThat(game.getMessages().lines()).hasSize(2);
  }

  @Test
  void onlyWritesALineWhileNoticesAreOff() {
    AnnouncerFixture game = fixture();
    game.getBoard().setOpening(false);
    game.getAnnouncer().accept(game.kept(Results.first(AFTER_10_YEARS, 35)));

    game.turn();

    assertThat(game.getMessages().lines())
        .extracting(MessageLine::text)
        .containsExactly("First Result – After 10 Years: 35 points.");
  }

  @Test
  void opensNoNoticeForAResultBehindTheBest() {
    AnnouncerFixture game = fixture();
    game.keep(Results.first(AFTER_10_YEARS, 90), 1);
    game.getAnnouncer().accept(game.kept(Results.after(AFTER_10_YEARS, 35, 90)));

    game.turn();

    assertThat(game.getBoard().isShown()).isFalse();
  }

  @Test
  void tellsThePlaceOfAResultBehindTheBest() {
    AnnouncerFixture game = fixture();
    game.keep(Results.first(AFTER_10_YEARS, 90), 1);
    game.getAnnouncer().accept(game.kept(Results.after(AFTER_10_YEARS, 35, 90)));

    game.turn();

    assertThat(game.getMessages().lines())
        .extracting(MessageLine::text)
        .containsExactly("After 10 Years: 35 points. Place 2 of 2. Only 56 points to place 1.");
  }
}
