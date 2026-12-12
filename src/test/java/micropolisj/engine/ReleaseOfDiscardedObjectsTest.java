package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** The engine must not keep alive what was removed from it, or a long session grows memory. */
@NullMarked
class ReleaseOfDiscardedObjectsTest {
  private final Micropolis city = new Micropolis(new Random(1));

  @Test
  void releasesARemovedCityListener() {
    assertThat(removedCityListener().isReleased()).isTrue();
  }

  @Test
  void releasesARemovedMapListener() {
    assertThat(removedMapListener().isReleased()).isTrue();
  }

  @Test
  void releasesARemovedEarthquakeListener() {
    assertThat(removedEarthquakeListener().isReleased()).isTrue();
  }

  @Test
  void releasesAFinishedSprite() {
    assertThat(finishedExplosion().isReleased()).isTrue();
  }

  private ReleaseProbe removedCityListener() {
    CityListener listener =
        new CityListener() {
          @Override
          public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {}

          @Override
          public void citySound(Sound sound, CityLocation loc) {}

          @Override
          public void censusChanged() {}

          @Override
          public void demandChanged() {}

          @Override
          public void evaluationChanged() {}

          @Override
          public void fundsChanged() {}

          @Override
          public void optionsChanged() {}
        };
    city.addListener(listener);
    city.removeListener(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe removedMapListener() {
    MapListener listener =
        new MapListener() {
          @Override
          public void mapOverlayDataChanged() {}

          @Override
          public void spriteMoved(Sprite sprite) {}

          @Override
          public void tileChanged(int xpos, int ypos) {}

          @Override
          public void wholeMapChanged() {}
        };
    city.addMapListener(listener);
    city.removeMapListener(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe removedEarthquakeListener() {
    EarthquakeListener listener =
        new EarthquakeListener() {
          @Override
          public void earthquakeStarted() {}
        };
    city.addEarthquakeListener(listener);
    city.removeEarthquakeListener(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe finishedExplosion() {
    city.makeExplosionAt(50, 50);
    Sprite explosion = city.allSprites()[0];
    while (city.allSprites().length > 0) {
      city.animate();
    }
    return new ReleaseProbe(explosion);
  }
}
