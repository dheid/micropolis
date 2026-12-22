package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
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

  @Test
  void tellsTheListenersInEveryFrameWhileATileLoops() {
    city.getCityMap().setTile(60, 50, TileConstants.FOUNTAIN);
    city.getMapEvents().subscribe(listener);

    TownFixture.tick(city, 3);

    assertThat(listener.getEvents()).hasSize(3).containsOnly("animation");
  }

  @Test
  void reportsNothingOnceTheLoopingTileIsGone() {
    city.getCityMap().setTile(60, 50, TileConstants.FOUNTAIN);
    TownFixture.tick(city, 2);
    city.getCityMap().setTile(60, 50, TileConstants.DIRT);
    city.getMapEvents().subscribe(listener);

    TownFixture.tick(city, 1);

    assertThat(listener.getEvents()).isEmpty();
  }

  @Test
  void anExplosionRunsOnAMapThatStoodStillBefore() {
    TownFixture.tick(city, 5);
    city.getCityMap().setTile(60, 50, TileConstants.TINYEXP);

    TownFixture.tick(city, 3);

    assertThat(city.getCityMap().getTile(60, 50)).isEqualTo((char) (TileConstants.TINYEXP + 3));
  }

  /** Loading and checkpoints write the tiles without going through the methods of the map. */
  @Test
  void anExplosionOfARestoredCityRunsOnAMapThatStoodStillBefore() {
    city.getCityMap().setTile(60, 50, TileConstants.TINYEXP);
    CityCheckpoint exploding = city.getStorage().getCheckpoints().capture();
    City still = TownFixture.flatCity(1);
    TownFixture.tick(still, 5);
    still.getStorage().getCheckpoints().restore(exploding);

    TownFixture.tick(still, 1);

    assertThat(still.getCityMap().getTile(60, 50)).isEqualTo((char) (TileConstants.TINYEXP + 1));
  }
}
