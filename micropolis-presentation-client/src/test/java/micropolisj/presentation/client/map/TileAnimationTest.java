package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class TileAnimationTest {
  private final TileAnimation animation = new TileAnimation();
  private final List<MapListener> listeners = new ArrayList<>();
  private final List<String> heard = new ArrayList<>();
  private final MapListener listener = new RecordingMapListener(heard);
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

  private void animate() {
    listeners.forEach(MapListener::tilesAnimated);
  }

  @Test
  void showsTheNextImagesAtFirst() {
    gated.events().subscribe(listener);

    animate();

    assertThat(heard).containsExactly("animated");
  }

  @Test
  void showsNoNextImageWhileSwitchedOff() {
    gated.events().subscribe(listener);
    animation.setOn(false);

    animate();

    assertThat(heard).isEmpty();
  }

  @Test
  void stillTellsOfChangedTilesWhileSwitchedOff() {
    gated.events().subscribe(listener);
    animation.setOn(false);

    listeners.forEach(added -> added.tileChanged(1, 2));

    assertThat(heard).containsExactly("tile 1 2");
  }

  @Test
  void letsGoOfAnUnsubscribedListener() {
    gated.events().subscribe(listener);

    gated.events().unsubscribe(listener);

    assertThat(listeners).isEmpty();
  }
}
