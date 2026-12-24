package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.TileTints
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val STEP = 192L
private const val SPEED = 8
private const val EAST = 3
private const val SOUTH = 5

// as small as holds the sprite
private const val SIDE = 160

/** With smooth sprites the large map draws a turning airplane on a curve. */
@OptIn(ExperimentalTestApi::class)
class SpriteCurveOnMapTest {
  private val curtain = Curtain()

  /**
   * The map after an airplane flew east and turned south; [prepare] sets the state before and
   * [afterwards] after the flight.
   */
  private fun flown(
    prepare: CityMapState.() -> Unit = {},
    afterwards: CityMapState.() -> Unit = {},
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      val events = RecordedEvents()
      val sprite = TurningSprite()
      val city = builtCity().mapSource
      val source =
        MapSource(
          city.tiles(),
          city.overlays(),
          { arrayOf<SpriteView>(sprite) },
          events,
          { WindDirection.EAST },
        )
      val state = CityMapState(source, TILE, StoppedTimer)
      state.prepare()
      mainClock.autoAdvance = false
      setContent { SmallMap(state, gpu = false, width = SIDE, curtain = curtain) }
      curtain.pass(mainClock, 100)
      repeat(6) { fly(events, sprite, SPEED, 0, EAST) }
      repeat(3) { fly(events, sprite, 0, SPEED, SOUTH) }
      runOnIdle { state.afterwards() }
      curtain.pass(mainClock, 2 * STEP)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  private fun ComposeUiTest.fly(
    events: RecordedEvents,
    sprite: TurningSprite,
    dx: Int,
    dy: Int,
    frame: Int,
  ) {
    runOnIdle {
      sprite.step(dx, dy, frame)
      events.send { it.spriteMoved(sprite) }
    }
    curtain.pass(mainClock, STEP)
  }

  private val asTheSimulationPlacedIt: IntArray by lazy { flown() }

  @Test
  fun `draws a turning airplane on a curve`() {
    assertThat(flown({ smoothSprites = true })).isNotEqualTo(asTheSimulationPlacedIt)
  }

  @Test
  fun `draws the turning airplane as the simulation placed it with reduced motion`() {
    val reduced = flown({ setReducedMotion(true) })

    assertThat(
        flown({
          smoothSprites = true
          setReducedMotion(true)
        })
      )
      .isEqualTo(reduced)
  }

  @Test
  fun `knows the course the airplane flew before the curves were switched on`() {
    assertThat(flown(afterwards = { smoothSprites = true }))
      .isEqualTo(flown({ smoothSprites = true }))
  }

  @Test
  fun `keeps the course of the airplane when the tint of the map changes`() {
    val evening = TileTints.dayLight(0.75f)

    assertThat(flown({ smoothSprites = true }, { tint = evening }))
      .isEqualTo(
        flown({
          smoothSprites = true
          tint = evening
        })
      )
  }
}
