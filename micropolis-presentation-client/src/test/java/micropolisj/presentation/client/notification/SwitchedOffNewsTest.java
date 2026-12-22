package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class SwitchedOffNewsTest {
  private final MessageLog log = new MessageLog();
  private final NotificationBoard board =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);

  @Test
  void writesNoMessageWhileMessagesAreOff() {
    log.setWritten(false);

    log.appendCityMessage(MicropolisMessage.NEED_RES, null);

    assertThat(log.lines()).isEmpty();
  }

  @Test
  void keepsTheLinesWrittenBefore() {
    log.append("before");

    log.setWritten(false);

    assertThat(log.lines()).hasSize(1);
  }

  @Test
  void opensNoNoticeWhileNoticesAreOff() {
    board.setOpening(false);

    board.cityMessage(MicropolisMessage.HIGH_CRIME, new CityLocation(3, 4), 0);

    assertThat(board.isShown()).isFalse();
  }

  @Test
  void closesTheOpenNoticeWhenSwitchedOff() {
    board.cityMessage(MicropolisMessage.HIGH_CRIME, new CityLocation(3, 4), 0);

    board.setOpening(false);

    assertThat(board.isShown()).isFalse();
  }
}
