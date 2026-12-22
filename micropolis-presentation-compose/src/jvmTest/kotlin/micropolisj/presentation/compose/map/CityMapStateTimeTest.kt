package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.time.Clock
import java.util.Random
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.offset
import org.junit.jupiter.api.Test

private const val STEP = 100L

/** The time the map of a state moves by, which a film sets instead of the time of the computer. */
class CityMapStateTimeTest {
  private var now = 5_000L

  private val state: CityMapState =
    ImageComposeScene(1, 1) {}
      .close()
      .let {
        CityMapState(
          City(Random(1)).mapSource,
          TILE,
          StoppedTimer,
          Clock.systemUTC(),
          millis = { now },
        )
      }

  @Test
  fun `blends the loops of its layer by its own time`() {
    val layer = state.layerOf(state.city)
    layer.tilesAnimated()
    now += STEP
    layer.tilesAnimated()
    now += STEP / 2

    assertThat(layer.blendShare()).isEqualTo(0.5f, offset(1e-6f))
  }
}
