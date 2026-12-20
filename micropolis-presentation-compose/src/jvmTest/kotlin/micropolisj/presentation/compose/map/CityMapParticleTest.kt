package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.effect.DOT_COLOR
import micropolisj.presentation.compose.effect.fallingField
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The particles lie over the large map and follow its reduced motion. */
@OptIn(ExperimentalTestApi::class)
class CityMapParticleTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
  }

  private fun ComposeUiTest.colors(): List<Int> =
    onRoot().captureToImage().toPixelMap().let { pixels -> pixels.buffer.map { it } }

  @Test
  fun drawsTheParticlesOverTheMap() = runComposeUiTest {
    state.particles = fallingField()
    show()

    assertThat(colors()).contains(DOT_COLOR)
  }

  @Test
  fun drawsNoParticleWithReducedMotion() = runComposeUiTest {
    state.particles = fallingField()
    state.setReducedMotion(true)
    show()

    assertThat(colors()).doesNotContain(DOT_COLOR)
  }

  @Test
  fun stopsTheParticlesWithReducedMotion() {
    state.particlesRunning = true

    state.setReducedMotion(true)

    assertThat(state.particlesRunning).isFalse()
  }

  @Test
  fun releasesAFieldThatItNoLongerHolds() = runComposeUiTest {
    state.particles = fallingField()
    val probe = ReleaseProbe(checkNotNull(state.particles))
    show()
    waitForIdle()

    state.particles = null
    waitForIdle()

    assertThat(probe.isReleased()).isTrue()
  }
}
