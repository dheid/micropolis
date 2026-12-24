package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class TileAnimationRateTest {
  private final TileAnimation animation = new TileAnimation();
  private final List<MapListener> listeners = new ArrayList<>();
  private final List<String> heard = new ArrayList<>();
  private final List<String> heardByOther = new ArrayList<>();
  private final MapSource gated = animation.gate(source());

  private MapSource source() {
    MapSource city = new City(new Random(1)).getMapSource();
    MapEventSource events =
        new MapEventSource() {
          @Override
          public void subscribe(MapListener added) {
            listeners.add(added);
          }

          @Override
          public void unsubscribe(MapListener removed) {
            listeners.remove(removed);
          }
        };
    return new MapSource(
        city.tiles(), city.overlays(), city.sprites(), events, () -> WindDirection.EAST);
  }

  private void animate(int times) {
    for (int tick = 0; tick < times; tick++) {
      listeners.forEach(MapListener::tilesAnimated);
    }
  }

  @Test
  void showsEveryNextImageAtFullRate() {
    gated.events().subscribe(new RecordingMapListener(heard));

    animate(8);

    assertThat(heard).hasSize(8);
  }

  @Test
  void showsAQuarterOfTheNextImagesAtAQuarterOfTheRate() {
    gated.events().subscribe(new RecordingMapListener(heard));
    animation.showEvery(4);

    animate(8);

    assertThat(heard).containsExactly("animated", "animated");
  }

  @Test
  void showsTheFirstNextImageOnlyAfterTheGivenNumberOfTicks() {
    gated.events().subscribe(new RecordingMapListener(heard));
    animation.showEvery(2);

    animate(1);

    assertThat(heard).isEmpty();
  }

  @Test
  void countsForEveryMapOnItsOwn() {
    gated.events().subscribe(new RecordingMapListener(heard));
    gated.events().subscribe(new RecordingMapListener(heardByOther));
    animation.showEvery(2);

    animate(4);

    assertThat(heardByOther).hasSameSizeAs(heard);
  }

  @Test
  void stillTellsOfChangedTilesAtALowerRate() {
    gated.events().subscribe(new RecordingMapListener(heard));
    animation.showEvery(4);

    listeners.forEach(added -> added.tileChanged(1, 2));

    assertThat(heard).containsExactly("tile 1 2");
  }

  @Test
  void stillTellsOfMovedSpritesAtALowerRate() {
    gated.events().subscribe(new RecordingMapListener(heard));
    animation.showEvery(4);

    listeners.forEach(added -> added.spriteMoved(new StillSprite()));

    assertThat(heard).containsExactly("sprite");
  }

  @Test
  void showsEveryNextImageAgainAfterBackToFullRate() {
    gated.events().subscribe(new RecordingMapListener(heard));
    animation.showEvery(4);
    animation.showEvery(1);

    animate(3);

    assertThat(heard).hasSize(3);
  }

  @Test
  void rejectsARateBelowOne() {
    assertThatThrownBy(() -> animation.showEvery(0)).isInstanceOf(IllegalArgumentException.class);
  }
}
