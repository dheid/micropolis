package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** The engine must not keep alive what was removed from it, or a long session grows memory. */
@NullMarked
class ReleaseOfDiscardedObjectsTest {
  private final CityParts parts = new CityParts(new Random(1));
  private final City city = new City(parts);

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
          public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
            // nothing to do
          }

          @Override
          public void citySound(Sound sound, CityLocation loc) {
            // nothing to do
          }

          @Override
          public void censusChanged() {
            // nothing to do
          }

          @Override
          public void demandChanged() {
            // nothing to do
          }

          @Override
          public void evaluationChanged() {
            // nothing to do
          }

          @Override
          public void fundsChanged() {
            // nothing to do
          }

          @Override
          public void optionsChanged() {
            // nothing to do
          }
        };
    city.getCityEvents().subscribe(listener);
    city.getCityEvents().unsubscribe(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe removedMapListener() {
    MapListener listener =
        new MapListener() {
          @Override
          public void mapOverlayDataChanged() {
            // nothing to do
          }

          @Override
          public void spriteMoved(SpriteView sprite) {
            // nothing to do
          }

          @Override
          public void tileChanged(int xpos, int ypos) {
            // nothing to do
          }

          @Override
          public void tilesAnimated() {
            // nothing to do
          }

          @Override
          public void wholeMapChanged() {
            // nothing to do
          }
        };
    city.getMapEvents().subscribe(listener);
    city.getMapEvents().unsubscribe(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe removedEarthquakeListener() {
    EarthquakeListener listener =
        new EarthquakeListener() {
          @Override
          public void earthquakeStarted() {
            // nothing to do
          }
        };
    city.getMapEvents().addEarthquakeListener(listener);
    city.getMapEvents().removeEarthquakeListener(listener);
    return new ReleaseProbe(listener);
  }

  private ReleaseProbe finishedExplosion() {
    parts.getSpawner().explodeAt(50, 50);
    SpriteView explosion = city.getMapSource().sprites().get()[0];
    while (city.getMapSource().sprites().get().length > 0) {
      city.getSimulation().step().animate();
    }
    return new ReleaseProbe(explosion);
  }
}
