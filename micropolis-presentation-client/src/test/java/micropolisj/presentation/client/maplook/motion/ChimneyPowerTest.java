package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The factories without a smoke loop, which smoke while they have power. */
class ChimneyPowerTest {
  /** The chimney lies right of and above the center, two tile numbers below it. */
  private static final int CENTER_TO_CHIMNEY = 2;

  private final SmokeMap map = new SmokeMap(3, 3);

  @ParameterizedTest
  @ValueSource(ints = {634, 661, 670})
  void smokesAboveAPoweredZone(int center) {
    map.set(1, 1, center).power(1, 1).set(2, 0, center - CENTER_TO_CHIMNEY);

    assertThat(ChimneyTiles.smokes(map, 2, 0)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {634, 661, 670})
  void doesNotSmokeAboveAZoneWithoutPower(int center) {
    map.set(1, 1, center).set(2, 0, center - CENTER_TO_CHIMNEY);

    assertThat(ChimneyTiles.smokes(map, 2, 0)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {TileConstants.IZB, 625})
  void doesNotSmokeAboveAZoneWithoutSuchAChimney(int center) {
    map.set(1, 1, center).power(1, 1).set(2, 0, center - CENTER_TO_CHIMNEY);

    assertThat(ChimneyTiles.smokes(map, 2, 0)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {634, 661, 670})
  void doesNotSmokeWhereTheZoneIsGone(int center) {
    map.set(1, 1, TileConstants.DIRT).power(1, 1).set(2, 0, center - CENTER_TO_CHIMNEY);

    assertThat(ChimneyTiles.smokes(map, 2, 0)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {634, 661, 670})
  void doesNotSmokeAtTheEdgeOfTheMap(int center) {
    map.set(2, 2, center - CENTER_TO_CHIMNEY);

    assertThat(ChimneyTiles.smokes(map, 2, 2)).isFalse();
  }
}
