package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.maplook.zone.ZoneStep;
import org.junit.jupiter.api.Test;

/** How many zones get an effect, and which changes give none. */
class GrowthSparklesLimitTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 40;
  private static final int ZONES = 50;

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final GrowthSparkles sparkles = new GrowthSparkles(view, new Random(1));

  GrowthSparklesLimitTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void zonesChange(ZoneStep step) {
    IntStream.range(0, ZONES)
        .forEach(i -> sparkles.zoneChanged(2 + i % 10 * 3, 2 + i / 10 * 3, step));
  }

  @Test
  void givesAtMostEightZonesAnEffectInOneStep() {
    zonesChange(ZoneStep.GREW);

    assertThat(PuffList.puffsOf(sparkles))
        .hasSize(GrowthSparkles.MAX_PER_SECOND * GrowthSparkles.SPARKLES);
  }

  @Test
  void answersAStepThatIsNewLikeAnyGrowth() {
    sparkles.zoneChanged(2, 2, ZoneStep.GREW_HIGHER);

    assertThat(PuffList.puffsOf(sparkles)).hasSize(GrowthSparkles.SPARKLES);
  }

  @Test
  void givesNoEffectWhereNothingHappened() {
    zonesChange(ZoneStep.SAME);

    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }

  @Test
  void givesADeclinedZoneOneGrayPuff() {
    sparkles.zoneChanged(2, 2, ZoneStep.DECLINED);

    assertThat(PuffList.puffsOf(sparkles)).hasSize(1);
  }

  @Test
  void letsTheGrayPuffSink() {
    sparkles.zoneChanged(2, 2, ZoneStep.DECLINED);
    sparkles.advance(100);
    float earlier = PuffList.puffsOf(sparkles).get(0).y();
    sparkles.advance(400);

    assertThat(PuffList.puffsOf(sparkles).get(0).y()).isGreaterThan(earlier);
  }

  @Test
  void givesTheNextSecondANewShareOfZones() {
    zonesChange(ZoneStep.GREW);
    sparkles.advance(1000);
    zonesChange(ZoneStep.GREW);

    assertThat(PuffList.puffsOf(sparkles))
        .hasSize(GrowthSparkles.MAX_PER_SECOND * GrowthSparkles.SPARKLES);
  }
}
