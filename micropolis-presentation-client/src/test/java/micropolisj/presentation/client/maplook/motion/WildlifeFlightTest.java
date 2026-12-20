package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.random.RandomGenerator;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** How a flock flies once it started. */
class WildlifeFlightTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);

  WildlifeFlightTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private Wildlife wildlife(RandomGenerator random) {
    return new Wildlife(() -> map, view, random);
  }

  private static List<Puff> birds(Wildlife wildlife) {
    return PuffList.puffsOf(wildlife);
  }

  @Test
  void flysInAVWithTheLeaderInFront() {
    map.set(10, 10, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    List<Puff> flock = birds(wildlife);

    assertThat(flock.subList(1, flock.size())).allMatch(bird -> bird.x() < flock.get(0).x());
  }

  @Test
  void flysInAStraightLine() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);
    float before = birds(wildlife).get(0).x();

    wildlife.advance(Wildlife.FLOCK_MILLIS / 2);

    float halfTheWay = Wildlife.FLOCK_TILES / 2f * TILE_SIZE / (VIEW_TILES * TILE_SIZE);
    assertThat(birds(wildlife).get(0).x() - before).isCloseTo(halfTheWay, within(1e-4f));
  }

  @Test
  void isGoneAfterItFlewItsTiles() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    wildlife.advance(Wildlife.FLOCK_MILLIS);

    assertThat(birds(wildlife)).isEmpty();
  }

  @Test
  void startsTheNextFlockAfterAPause() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);
    wildlife.advance(Wildlife.FLOCK_MILLIS);

    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2);

    assertThat(birds(wildlife)).hasSize(Wildlife.FLOCK_SIZE);
  }

  @Test
  void drawsDarkBirds() {
    map.set(5, 5, TileConstants.WOODS);
    Wildlife wildlife = wildlife(FixedRandom.LOWEST);
    wildlife.advance(Wildlife.FLOCK_PAUSE_MILLIS / 2 + Wildlife.FADE_MILLIS);

    assertThat(birds(wildlife).get(0).argb() & 0xFFFFFF).isEqualTo(Wildlife.BIRD_RGB);
  }
}
