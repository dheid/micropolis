package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.setting.InterpolationMode
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The setting Smooth Scaling chooses how the map scales its pictures. */
class MapScalingChoiceTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  @Test
  fun smoothsAlsoAtTheSizeOfThePictures() {
    // a display that scales by 1.5 makes the 16 pixels of a tile 24 on the screen
    assertThat(state.scaling).isEqualTo(MapScaling.SMOOTH)
  }

  @Test
  fun keepsThePixelsWithoutSmoothScaling() {
    state.interpolationMode = InterpolationMode.NEAREST_NEIGHBOR

    assertThat(state.scaling).isEqualTo(MapScaling.PIXELATED)
  }
}
