package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FROM = 48
private const val TO = 64
private const val HALF_WAY = 56
private const val FRAME = 16L
private const val STEP = 192L

// as small as holds the sprite
private const val SIDE = 160

/** With smooth sprites the large map draws a sprite on its way from its last position. */
@OptIn(ExperimentalTestApi::class)
class SpriteGlideOnMapTest {
  private val curtain = Curtain()
  private val events = RecordedEvents()
  // the monster glides straight; the others turn onto curves (SpriteCurveOnMapTest)
  private val sprite = GlidingSprite(FROM, TO, SpriteKind.GOD)
  private val state = CityMapState(flyingCity(), TILE, StoppedTimer)

  private fun flyingCity(): MapSource {
    val city = builtCity().mapSource
    return MapSource(
      city.tiles(),
      city.overlays(),
      { arrayOf<SpriteView>(sprite) },
      events,
      { WindDirection.EAST },
    )
  }

  private fun ComposeUiTest.showMap() {
    mainClock.autoAdvance = false
    setContent { SmallMap(state, gpu = false, width = SIDE, curtain = curtain) }
    curtain.pass(mainClock, 100)
  }

  private fun ComposeUiTest.move(millis: Long) {
    runOnIdle { events.send { it.spriteMoved(sprite) } }
    curtain.pass(mainClock, millis)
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

    curtain.pass(mainClock, 10 * STEP)

    assertThat(sprite.timesDrawn).isEqualTo(drawn)
  }
}
