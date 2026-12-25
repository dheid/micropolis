package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The notice about a result of the highscores among the other notices. */
class NotificationBoardResultTest {
  private static final Notice RESULT =
      new Notice("New Record", "After 10 Years", "35 points.", "", NoticeKind.MILESTONE, null, "");

  private final NotificationBoard board =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);

  private final AtomicInteger shown = new AtomicInteger();

  private void announce() {
    board.announceResult(() -> RESULT, shown::incrementAndGet);
  }

  private Notice notice() {
    return checkNotNull(board.getView()).notice();
  }

  @Test
  void opensTheNoticeOfAResult() {
    announce();

    assertThat(notice()).isEqualTo(RESULT);
  }

  @Test
  void opensNothingWhileNoticesAreOff() {
    board.setOpening(false);

    announce();

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void keepsTheCongratulationOfTheSameMarkAboveTheResult() {
    board.cityMessage(MicropolisMessage.POP_10K_REACHED, null, 0);
    Notice mark = notice();

    announce();

    assertThat(notice())
        .extracting(Notice::title, Notice::detail)
        .containsExactly(
            mark.title(), mark.detail() + "\n\nNew Record – After 10 Years\n35 points.");
  }

  @Test
  void leavesTheNoticeOfADisasterOpen() {
    board.cityMessage(MicropolisMessage.MELTDOWN_REPORT, null, 0);
    Notice disaster = notice();

    announce();

    assertThat(notice()).isEqualTo(disaster);
  }

  @Test
  void takesThePlaceOfAnAlert() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0);

    announce();

    assertThat(notice()).isEqualTo(RESULT);
  }
}
