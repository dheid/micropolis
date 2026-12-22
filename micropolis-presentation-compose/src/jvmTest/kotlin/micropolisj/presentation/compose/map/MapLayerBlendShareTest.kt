package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.offset
import org.junit.jupiter.api.Test

private const val STEP = 100L

/** How far the layer is into the step of the loops, from a clock the test sets. */
class MapLayerBlendShareTest {
  private var now = 5_000L

  private val layer: MapLayer = layerOf(City(Random(1)), nowMillis = { now }, reducedMotion = false)

  private fun twoSteps() {
    layer.tilesAnimated()
    now += STEP
    layer.tilesAnimated()
  }

  @Test
  fun `shows no blend before the loops took a step`() {
    assertThat(layer.blendShare()).isZero()
  }

  @Test
  fun `starts a step with nothing of the next image`() {
    twoSteps()

    assertThat(layer.blendShare()).isZero()
  }

  @Test
  fun `is halfway halfway through a step as long as the last one`() {
    twoSteps()
    now += STEP / 2

    assertThat(layer.blendShare()).isEqualTo(0.5f, offset(1e-6f))
  }

  @Test
  fun `forgets the steps when the map is replaced`() {
    twoSteps()
    now += STEP / 2

    layer.wholeMapChanged()

    assertThat(layer.blendShare()).isZero()
  }
}
