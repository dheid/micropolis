package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.PLANECRASH_REPORT;
import static micropolisj.gameplay.event.Sound.EXPLOSION_HIGH;
import static micropolisj.gameplay.event.Sound.HEAVYTRAFFIC;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** When the explosion of the engine is heard as before. */
class DisasterExplosionKeptTest {
  private static final CityLocation PLACE = new CityLocation(20, 15);
  private static final String BANG = "modern/explosion-high";

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  private void crashThenBang(CityLocation bang, int cityTime) {
    fixture.receiveAt(PLANECRASH_REPORT, PLACE, 100);
    fixture.engine(EXPLOSION_HIGH, bang, cityTime);
    fixture.turn();
  }

  @Test
  void elsewhere() {
    crashThenBang(new CityLocation(23, 15), 100);

    assertThat(fixture.played()).endsWith(BANG);
  }

  @Test
  void weeksLater() {
    crashThenBang(PLACE, 102);

    assertThat(fixture.played()).endsWith(BANG);
  }

  @Test
  void whenTheDisasterHasNoFile() {
    MessageSoundsFixture without =
        new MessageSoundsFixture((set, name) ->
            name.startsWith("disaster-") ? List.<URL>of() : MessageSoundsFixture.madeUp(set, name));
    without.receiveAt(PLANECRASH_REPORT, PLACE, 100);
    without.engine(EXPLOSION_HIGH, PLACE, 100);
    without.turn();

    assertThat(without.played()).containsExactly(BANG);
  }

  @Test
  void whenTheSameCrashStaysQuietBecauseItWasJustHeard() {
    fixture.receiveAt(PLANECRASH_REPORT, new CityLocation(5, 5), 98);
    crashThenBang(PLACE, 100);

    assertThat(fixture.played()).endsWith(BANG);
  }

  @Test
  void inAnotherCity() {
    fixture.receiveAt(PLANECRASH_REPORT, PLACE, 100);
    fixture.getNews().cityReplaced();
    fixture.engine(EXPLOSION_HIGH, PLACE, 100);
    fixture.turn();

    assertThat(fixture.played()).endsWith(BANG);
  }

  @Test
  void otherSoundsOfTheEngineDoNotWait() {
    fixture.engine(HEAVYTRAFFIC, PLACE, 100);

    assertThat(fixture.played()).containsExactly("modern/heavytraffic");
  }
}
