package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.EARTHQUAKE_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.MELTDOWN_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.PLANECRASH_REPORT;
import static micropolisj.gameplay.event.Sound.EXPLOSION_HIGH;
import static micropolisj.gameplay.event.Sound.EXPLOSION_LOW;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** A disaster with a sound of its own stands for the explosions that the engine asks for. */
class DisasterExplosionTest {
  private static final CityLocation PLACE = new CityLocation(20, 15);

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @Test
  void anEarthquakeReplacesTheExplosionThatIsAskedForBeforeItsReport() {
    fixture.engine(EXPLOSION_LOW, PLACE, 100);
    fixture.receiveAt(EARTHQUAKE_REPORT, PLACE, 100);
    fixture.turn();

    assertThat(fixture.played()).containsExactly("modern/disaster-earthquake");
  }

  @Test
  void aCrashReplacesItsBangAndTheExplosionThatFollows() {
    fixture.receiveAt(PLANECRASH_REPORT, PLACE, 100);
    fixture.engine(EXPLOSION_HIGH, PLACE, 100);
    fixture.turn();
    fixture.engine(EXPLOSION_HIGH, PLACE, 101);
    fixture.turn();

    assertThat(fixture.played()).containsExactly("modern/disaster-crash");
  }

  @Test
  void aMeltdownReplacesTheExplosionsAroundThePlant() {
    fixture.receiveAt(MELTDOWN_REPORT, PLACE, 100);
    fixture.engine(EXPLOSION_HIGH, new CityLocation(19, 14), 100);
    fixture.engine(EXPLOSION_HIGH, new CityLocation(22, 17), 100);
    fixture.turn();

    assertThat(fixture.played()).containsExactly("modern/disaster-meltdown");
  }
}
