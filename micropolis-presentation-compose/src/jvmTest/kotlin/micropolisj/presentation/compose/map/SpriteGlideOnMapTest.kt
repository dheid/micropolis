package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FROM = 160
private const val TO = 176
private const val HALF_WAY = 168
private const val FRAME = 16L
private const val STEP = 192L

/** With smooth sprites the large map draws a sprite on its way from its last position. */
@OptIn(ExperimentalTestApi::class)
class SpriteGlideOnMapTest {
  private val events = RecordedEvents()
  private val sprite = GlidingSprite(FROM, TO)
  private val state = CityMapState(flyingCity(), TILE, StoppedTimer)

  private fun flyingCity(): MapSource {
    val city = builtCity().mapSource
    return MapSource(city.tiles(), city.overlays(), { arrayOf<SpriteView>(sprite) }, events)
  }

  private fun ComposeUiTest.showMap() {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }
    mainClock.advanceTimeBy(100)
  }

  private fun ComposeUiTest.move(millis: Long) {
    runOnIdle { events.send { it.spriteMoved(sprite) } }
    mainClock.advanceTimeBy(millis)
  }

  /** Two steps, the second one [millis] after it began. */
  private fun ComposeUiTest.secondStep(millis: Long) {
    move(STEP)
    move(FRAME + millis)
  }

  private fun ComposeUiTest.mapPixels(): List<Color> {
    val pixels: PixelMap = onNodeWithTag("map").captureToImage().toPixelMap()
    return (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> pixels[x, y] } }
  }

  /** The map with the sprite standing at [position]. */
  private fun ComposeUiTest.standingAt(position: Int): List<Color> {
    sprite.from = position
    sprite.to = position
    move(2 * STEP)
    return mapPixels()
  }

  @Test
  fun `draws the sprite half way in the middle of the step`() = runComposeUiTest {
    state.smoothSprites = true
    showMap()
    secondStep(STEP / 2)

    val shown = mapPixels()

    assertThat(shown).isEqualTo(standingAt(HALF_WAY))
  }

  @Test
  fun `draws the sprite at its new position after the step`() = runComposeUiTest {
    state.smoothSprites = true
    showMap()
    secondStep(2 * STEP)

    val shown = mapPixels()

    assertThat(shown).isEqualTo(standingAt(TO))
  }

  @Test
  fun `draws the sprite at its new position at once when off`() = runComposeUiTest {
    showMap()
    secondStep(FRAME)

    val shown = mapPixels()

    assertThat(shown).isEqualTo(standingAt(TO))
  }

  @Test
  fun `draws the sprite at its new position at once with reduced motion`() = runComposeUiTest {
    state.smoothSprites = true
    state.setReducedMotion(true)
    showMap()
    secondStep(FRAME)

    val shown = mapPixels()

    assertThat(shown).isEqualTo(standingAt(TO))
  }

  @Test
  fun `draws no further frame after the glide`() = runComposeUiTest {
    state.smoothSprites = true
    showMap()
    secondStep(2 * STEP)
    val drawn = sprite.timesDrawn

    mainClock.advanceTimeBy(10 * STEP)

    assertThat(sprite.timesDrawn).isEqualTo(drawn)
  }
}
