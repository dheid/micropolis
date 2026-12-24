package micropolisj.presentation.client.audio;

import static com.google.common.base.Preconditions.checkState;
import static micropolisj.gameplay.event.MicropolisMessage.COPTER_CRASH_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.FIRE_REPORT;
import static micropolisj.gameplay.event.MicropolisMessage.PLANECRASH_REPORT;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** How often a disaster is heard. */
class DisasterSoundsRepeatTest {
  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @Test
  void aSpreadingFireIsHeardOnce() {
    burnForest();

    assertThat(fixture.played()).containsExactly("modern/disaster-fire");
  }

  @Test
  void anotherFireMonthsLaterIsHeardAgain() {
    fixture.receive(FIRE_REPORT, 100);
    fixture.receive(FIRE_REPORT, 112);

    assertThat(fixture.played()).hasSize(2);
  }

  @Test
  void anotherFireWithinTheSeasonStaysQuiet() {
    fixture.receive(FIRE_REPORT, 100);
    fixture.receive(FIRE_REPORT, 111);

    assertThat(fixture.played()).hasSize(1);
  }

  @Test
  void aCollisionOfTwoIsOneCrash() {
    CityLocation at = new CityLocation(10, 10);
    fixture.getNews().received(PLANECRASH_REPORT, at, 100);
    fixture.getNews().received(COPTER_CRASH_REPORT, at, 100);

    assertThat(fixture.played()).containsExactly("modern/disaster-crash");
  }

  /** Lights a fire in a forest and lets it spread, the reports going to the news. */
  private void burnForest() {
    City city = forest();
    city.getCityEvents().subscribe(listener(city));
    city.getDisasters().fire();
    for (int step = 0; step < 2_000; step++) {
      city.getSimulation().step().animate();
    }
    checkState(burntTiles(city) > 1, "the fire did not spread");
  }

  private static City forest() {
    City city = new City(new Random(3));
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.WOODS);
      }
    }
    return city;
  }

  private static long burntTiles(City city) {
    long burnt = 0;
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        if (city.getCityMap().getTile(x, y) != TileConstants.WOODS) {
          burnt++;
        }
      }
    }
    return burnt;
  }

  private CityListener listener(City city) {
    return new CityListener() {
      @Override
      public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
        if (message == FIRE_REPORT) {
          fixture.receiveAt(message, loc, city.getSimulation().time().getCityTime());
        }
      }

      @Override
      public void citySound(Sound sound, CityLocation loc) {
        // only the reports are of interest
      }

      @Override
      public void fundsChanged() {
        // no money is spent here
      }

      @Override
      public void optionsChanged() {
        // no option is chosen here
      }
    };
  }
}
