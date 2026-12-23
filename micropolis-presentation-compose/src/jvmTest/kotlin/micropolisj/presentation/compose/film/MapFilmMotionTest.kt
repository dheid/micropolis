package micropolisj.presentation.compose.film

import micropolisj.presentation.client.maplook.effect.HeatHaze
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000
private const val LAST_FRAMES = 10

/** What moves in a film follows the time of the film, however long the computer draws a frame. */
class MapFilmMotionTest {
  private val city = builtCity().mapSource

  /** The air above the roof of the power plant. */
  private val haze =
    shotOf(
      setOf(MapEffect.HEAT_HAZE),
      row = PLANT_ROW - HeatHaze.RISE_TILES,
      framesPerSecond = FEW_FRAMES_PER_SECOND,
    )

  @Test
  fun `shows the night look of a modern city`() {
    assertThat(framesOf(city, shotOf(setOf(MapEffect.NIGHT_LOOK)), 1).single())
      .isNotEqualTo(framesOf(city, shotOf(), 1).single())
  }

  @Test
  fun `lets the hot air over the power plant shimmer`() {
    val frames = framesOf(city, haze, SECOND)

    assertThat(frames.last()).isNotEqualTo(frames.first())
  }

  @Test
  fun `shows the same frames whenever it is filmed`() {
    assertThat(framesOf(city, haze, SECOND)).isEqualTo(framesOf(city, haze, SECOND))
  }

  @Test
  fun `keeps the smoke of the chimneys however far apart its frames are`() {
    val pastSlowSample = 5 * SECOND
    val smoke = shotOf(setOf(MapEffect.CHIMNEY_SMOKE))

    // nothing but the smoke moves over a city that is not advanced
    assertThat(framesOf(city, smoke, pastSlowSample).takeLast(LAST_FRAMES).distinct())
      .hasSizeGreaterThan(1)
  }
}
