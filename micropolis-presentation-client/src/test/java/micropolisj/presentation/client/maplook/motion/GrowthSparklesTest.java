package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** The sparkles that rise over a zone that grew. */
class GrowthSparklesTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int NEXT_DENSITY = TileConstants.RZB + 9;

  private final SmokeMap map = new SmokeMap(120, 100).set(5, 5, TileConstants.RZB);
  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final GrowthSparkles sparkles = new GrowthSparkles(() -> map, view, new Random(1));

  GrowthSparklesTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  private void zoneGrows() {
    map.set(5, 5, NEXT_DENSITY);
    sparkles.tileChanged(5, 5);
  }

  @Test
  void showsNothingBeforeAZoneChanges() {
    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }

  @Test
  void isSettledBeforeAZoneChanges() {
    assertThat(sparkles.isSettled()).isTrue();
  }

  @Test
  void showsFiveSparklesAbove100MillisAfterAZoneGrew() {
    zoneGrows();
    sparkles.advance(100);

    assertThat(PuffList.puffsOf(sparkles)).hasSize(GrowthSparkles.SPARKLES);
  }

  @Test
  void raisesTheSparklesNearTheZone() {
    zoneGrows();
    sparkles.advance(100);

    assertThat(PuffList.puffsOf(sparkles))
        .allSatisfy(puff -> {
          assertThat(puff.x() * VIEW_TILES).isBetween(3.5f, 7.5f);
          assertThat(puff.y() * VIEW_TILES).isBetween(2.5f, 6f);
        });
  }

  @Test
  void showsNoSparkleAfterOneSecond() {
    zoneGrows();
    sparkles.advance(GrowthSparkles.LIFE_MILLIS + 100);

    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }

  @Test
  void isNotSettledWhileSparklesLive() {
    zoneGrows();

    assertThat(sparkles.isSettled()).isFalse();
  }

  @Test
  void isSettledAgainWhenTheSparklesAreGone() {
    zoneGrows();
    sparkles.advance(GrowthSparkles.LIFE_MILLIS);

    assertThat(sparkles.isSettled()).isTrue();
  }

  @Test
  void raisesTheSparklesWhileTheyLive() {
    zoneGrows();
    sparkles.advance(100);
    float earlier = PuffList.puffsOf(sparkles).get(0).y();
    sparkles.advance(400);

    assertThat(PuffList.puffsOf(sparkles).get(0).y()).isLessThan(earlier);
  }

  @Test
  void letsTheSparklesFade() {
    zoneGrows();
    sparkles.advance(100);
    int earlier = PuffList.puffsOf(sparkles).get(0).alpha();
    sparkles.advance(600);

    assertThat(PuffList.puffsOf(sparkles).get(0).alpha()).isLessThan(earlier);
  }

  @Test
  void showsNoSparkleOfAZoneOutOfView() {
    map.set(60, 50, TileConstants.RZB);
    sparkles.restart();
    map.set(60, 50, NEXT_DENSITY);
    sparkles.tileChanged(60, 50);

    assertThat(PuffList.puffsOf(sparkles)).isEmpty();
  }
}
