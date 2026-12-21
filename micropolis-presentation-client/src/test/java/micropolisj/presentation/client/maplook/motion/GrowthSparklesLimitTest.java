package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** How many zones get an effect, and which changes give none. */
class GrowthSparklesLimitTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 40;
  private static final int NEXT_DENSITY = TileConstants.RZB + 9;
  private static final int ZONES = 50;

  private final SmokeMap map = new SmokeMap(120, 100);
  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final GrowthSparkles sparkles = new GrowthSparkles(() -> map, view, new Random(1));

  GrowthSparklesLimitTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void zonesStandAt(int tile) {
    IntStream.range(0, ZONES).forEach(i -> map.set(2 + i % 10 * 3, 2 + i / 10 * 3, tile));
  }

  private void zonesChangeTo(int tile) {
    IntStream.range(0, ZONES)
        .forEach(i -> {
          map.set(2 + i % 10 * 3, 2 + i / 10 * 3, tile);
          sparkles.tileChanged(2 + i % 10 * 3, 2 + i / 10 * 3);
        });
  }

  @Test
  void givesAtMostEightZonesAnEffectInOneStep() {
    zonesStandAt(TileConstants.RZB);
    sparkles.restart();
    zonesChangeTo(NEXT_DENSITY);

    assertThat(PuffList.puffsOf(sparkles))
        .hasSize(GrowthSparkles.MAX_PER_SECOND * GrowthSparkles.SPARKLES);
  }

  @Test
  void givesNoEffectToZonesThatWereThereWhenTheCityWasLoaded() {
    zonesStandAt(NEXT_DENSITY);
    sparkles.restart();
    zonesChangeTo(NEXT_DENSITY);

    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }

  @Test
  void givesADeclinedZoneOneGrayPuff() {
    zonesStandAt(NEXT_DENSITY);
    sparkles.restart();
    map.set(2, 2, TileConstants.RZB);
    sparkles.tileChanged(2, 2);

    assertThat(PuffList.puffsOf(sparkles)).hasSize(1);
  }

  @Test
  void letsTheGrayPuffSink() {
    zonesStandAt(NEXT_DENSITY);
    sparkles.restart();
    map.set(2, 2, TileConstants.RZB);
    sparkles.tileChanged(2, 2);
    sparkles.advance(100);
    float earlier = PuffList.puffsOf(sparkles).get(0).y();
    sparkles.advance(400);

    assertThat(PuffList.puffsOf(sparkles).get(0).y()).isGreaterThan(earlier);
  }

  @Test
  void givesZonesThatBecomeRubbleNoEffect() {
    zonesStandAt(NEXT_DENSITY);
    sparkles.restart();
    zonesChangeTo(TileConstants.RUBBLE);

    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }

  @Test
  void givesTheNextSecondANewShareOfZones() {
    zonesStandAt(TileConstants.RZB);
    sparkles.restart();
    zonesChangeTo(NEXT_DENSITY);
    sparkles.advance(1000);
    zonesStandAt(TileConstants.RZB);
    sparkles.restart();
    zonesChangeTo(NEXT_DENSITY);

    assertThat(PuffList.puffsOf(sparkles))
        .hasSize(GrowthSparkles.MAX_PER_SECOND * GrowthSparkles.SPARKLES);
  }
}
