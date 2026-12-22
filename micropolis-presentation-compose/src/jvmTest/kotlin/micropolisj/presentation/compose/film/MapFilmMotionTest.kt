package micropolisj.presentation.compose.film

import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000

/** What moves in a film follows the time of the film, however long the computer draws a frame. */
class MapFilmMotionTest {
  private val city = builtCity().mapSource
  private val haze = shotOf(setOf(MapEffect.HEAT_HAZE))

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
    val slowSample = 6 * SECOND
    val smoke = shotOf(setOf(MapEffect.CHIMNEY_SMOKE))

    assertThat(framesOf(city, smoke, slowSample).takeLast(FRAMES_PER_SECOND))
      .isNotEqualTo(framesOf(city, shotOf(), slowSample).takeLast(FRAMES_PER_SECOND))
  }
}
