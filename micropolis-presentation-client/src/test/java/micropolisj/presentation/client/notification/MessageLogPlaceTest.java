package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** A line of a message that happened somewhere leads to that place. */
class MessageLogPlaceTest {
  private final MessageLog log = new MessageLog();

  @Test
  void keepsThePlaceOfAMessage() {
    log.appendCityMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(3, 4));

    assertThat(log.lines().get(0).place())
        .isEqualTo(new PlacedMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(3, 4)));
  }

  @Test
  void leadsNowhereWithoutAPlace() {
    log.appendCityMessage(MicropolisMessage.NEED_RES, null);

    assertThat(log.lines().get(0).place()).isNull();
  }

  @Test
  void leadsARepeatedLineToTheLatestPlace() {
    log.appendCityMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(3, 4));

    log.appendCityMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(5, 6));

    assertThat(log.lines().get(0).place())
        .isEqualTo(new PlacedMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(5, 6)));
  }

  @Test
  void marksADisasterApartFromAWarning() {
    log.appendCityMessage(MicropolisMessage.TORNADO_REPORT, null);

    assertThat(log.lines().get(0).kind()).isEqualTo(MessageKind.DISASTER);
  }
}
