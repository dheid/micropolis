package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.Landmark;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LandmarkHeightTest {

  @ParameterizedTest
  @EnumSource
  void castsAShadow(Landmark landmark) {
    assertThat(TileHeights.heightOf(landmark.getTile())).isPositive();
  }
}
