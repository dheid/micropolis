package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The button of the notice about a result of the highscores. */
class NotificationBoardResultButtonTest {
  private static final Notice RESULT =
      new Notice("New Record", "After 10 Years", "35 points.", "", NoticeKind.MILESTONE, null, "");

  private final NotificationBoard board =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);

  private final AtomicInteger shown = new AtomicInteger();

  private void announce() {
    board.announceResult(() -> RESULT, shown::incrementAndGet);
  }

  @Test
  void offersTheHighscores() {
    announce();

    assertThat(board.isOfferingHighscores()).isTrue();
  }

  @Test
  void showsTheHighscoresWithTheButton() {
    announce();

    board.getButtonAction().run();

    assertThat(shown).hasValue(1);
  }

  @Test
  void closesWithTheButton() {
    announce();

    board.getButtonAction().run();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void offersTheHighscoresNoLongerAfterANoticeOfTheCity() {
    announce();

    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0);

    assertThat(board.isOfferingHighscores()).isFalse();
  }
}
