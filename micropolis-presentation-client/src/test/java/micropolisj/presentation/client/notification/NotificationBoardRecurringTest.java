package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The notice of a lasting problem opens once, not with every repeat of the advice. */
class NotificationBoardRecurringTest {
  private final NotificationBoard board =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);

  @Test
  void keepsAClosedAdviceClosedOnItsRepeat() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 100);
    board.dismiss();

    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 164);

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void opensTheAdviceAgainForAnotherCity() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 100);
    board.showCity(new City(new Random(2)).getMapSource());

    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 164);

    assertThat(board.isShown()).isTrue();
  }

  @Test
  void tellsWhatTheOpenNoticeIsAbout() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 100);

    assertThat(board.getOpenMessage()).isEqualTo(MicropolisMessage.HIGH_CRIME);
  }
}
