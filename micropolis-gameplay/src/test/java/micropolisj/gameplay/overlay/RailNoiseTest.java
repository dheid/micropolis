package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.getPollutionValue;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What a rail tile adds to the pollution of its place with {@link CityRule#RAIL_NOISE}. */
class RailNoiseTest {

  private final TrafficMap traffic = new TrafficMap(8, 8);
  private final CitySettings settings = TownFixture.flatParts(1).getSettings();
  private final RailNoise noise = new RailNoise(traffic.getDensity(), settings);

  RailNoiseTest() {
    settings.setMode(GameMode.MODERN);
  }

  private int noiseOfARailWithDensity(int density) {
    traffic.getDensity().setValue(2, 2, density);
    return noise.pollutionOf(LHRAIL, 2, 2);
  }

  @Test
  void aBusyLineEmitsAHalfOfWhatARoadOfLightTrafficEmits() {
    assertThat(noiseOfARailWithDensity(100)).isEqualTo(getPollutionValue(LTRFBASE) / 2);
  }

  @Test
  void aCrowdedLineEmitsAHalfOfWhatARoadOfHeavyTrafficEmits() {
    assertThat(noiseOfARailWithDensity(200)).isEqualTo(getPollutionValue(HTRFBASE) / 2);
  }

  @Test
  void anIdleTrackEmitsNothing() {
    assertThat(noiseOfARailWithDensity(0)).isZero();
  }

  @Test
  void aLineAtTheLimitOfNoCarsEmitsNothing() {
    assertThat(noiseOfARailWithDensity(64)).isZero();
  }

  @Test
  void aRailUnderAPowerLineEmitsToo() {
    traffic.getDensity().setValue(2, 2, 100);

    assertThat(noise.pollutionOf(RAILHPOWERV, 2, 2)).isPositive();
  }

  @Test
  void aRoadEmitsNothingMore() {
    traffic.getDensity().setValue(2, 2, 200);

    assertThat(noise.pollutionOf(HTRFBASE, 2, 2)).isZero();
  }

  @Test
  void emitsNothingWithTheRuleOff() {
    settings.switchRule(CityRule.RAIL_NOISE, /* on= */ false);

    assertThat(noiseOfARailWithDensity(200)).isZero();
  }

  @Test
  void emitsNothingWithoutACapacityOfTheRail() {
    settings.switchRule(CityRule.RAIL_CAPACITY, /* on= */ false);

    assertThat(noiseOfARailWithDensity(200)).isZero();
  }

  @Test
  void emitsNothingWithoutCheapestRoutes() {
    settings.switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);

    assertThat(noiseOfARailWithDensity(200)).isZero();
  }
}
