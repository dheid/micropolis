package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.EARTHQUAKE_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.FIRE_REPORT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** Where a disaster is heard from, in a view of the north western 40 by 30 tiles. */
class DisasterSoundsTest {
  private static final CityLocation FAR_EAST = new CityLocation(110, 15);

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @Test
  void comesFromThePlaceOfItsReport() {
    fixture.receiveAt(FIRE_REPORT, new CityLocation(35, 15), 100);

    assertThat(fixture.getCues()).singleElement().matches(cue -> cue.placement().pan() > 0);
  }

  @Test
  void isHeardHoweverFarAwayItIs() {
    fixture.receiveAt(FIRE_REPORT, FAR_EAST, 100);

    assertThat(fixture.getCues()).singleElement().matches(cue -> cue.placement().level() > 0);
  }

  @Test
  void anEarthquakeShakesTheWholeCity() {
    fixture.receiveAt(EARTHQUAKE_REPORT, FAR_EAST, 100);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue -> cue.placement().equals(SoundPlacement.CENTRED));
  }
}
