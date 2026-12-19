package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** What the frames between the simulation steps change on the map, and what they only show. */
class TileAnimationTest {

  private final City city = TownFixture.flatCity(1);
  private final RecordingListener listener = new RecordingListener();

  @Test
  void anExplosionKeepsItsTilePowered() {
    city.getCityMap().setTile(60, 50, TileConstants.TINYEXP);
    city.getCityMap().setTilePower(60, 50, /* power= */ true);

    city.getSimulation().step().animate();

    assertThat(city.getCityMap().isTilePowered(60, 50)).isTrue();
  }

  @Test
  void anExplosionRunsOnTheMapBecauseItEndsInAnotherTile() {
    city.getCityMap().setTile(60, 50, TileConstants.TINYEXP);

    city.getSimulation().step().animate();

    assertThat(city.getCityMap().getTile(60, 50)).isEqualTo((char) (TileConstants.TINYEXP + 1));
  }

  @Test
  void aLoopLeavesTheTileOnTheMap() {
    city.getCityMap().setTile(60, 50, TileConstants.FOUNTAIN);

    city.getSimulation().step().animate();

    assertThat(city.getCityMap().getTile(60, 50)).isEqualTo(TileConstants.FOUNTAIN);
  }

  @Test
  void aFrameWithoutASimulationStepLeavesTheTownUnchanged() {
    City town = TownFixture.town(7);
    TownFixture.tick(town, 2_000);
    char[][] before =
        Arrays.stream(town.getCityMap().getTiles()).map(char[]::clone).toArray(char[][]::new);

    TownFixture.tick(town, 1);

    assertThat(town.getCityMap().getTiles()).isDeepEqualTo(before);
  }

  @Test
  void tellsTheListenersOnceAFrameThatLoopsShowTheirNextImage() {
    city.getCityMap().setTile(60, 50, TileConstants.FOUNTAIN);
    city.getCityMap().setTile(61, 50, TileConstants.FOUNTAIN);
    city.getMapEvents().subscribe(listener);

    city.getSimulation().step().animate();

    assertThat(listener.getEvents()).containsExactly("animation");
  }

  @Test
  void reportsNothingWhileNoTileLoops() {
    city.getMapEvents().subscribe(listener);

    city.getSimulation().step().animate();

    assertThat(listener.getEvents()).isEmpty();
  }
}
