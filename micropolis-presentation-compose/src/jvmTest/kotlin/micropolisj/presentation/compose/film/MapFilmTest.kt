package micropolisj.presentation.compose.film

import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The frames of a film of the map: how many, how large and what part of the map they show. */
class MapFilmTest {
  private val city = builtCity().mapSource

  @Test
  fun `hands out the frames that start in the time`() {
    assertThat(framesOf(city, shotOf(), 100)).hasSize(3)
  }

  @Test
  fun `goes on with the frame after the last one`() {
    var frames = 0
    MapFilm(city, shotOf()).use { film ->
      film.roll(100) {}
      film.roll(100) { frames++ }
    }

    assertThat(frames).isEqualTo(3)
  }

  @Test
  fun `a frame holds four bytes for each pixel`() {
    assertThat(framesOf(city, shotOf(), 1).single()).hasSize(EDGE * EDGE * BYTES_PER_PIXEL)
  }

  @Test
  fun `shows the map from the first tile of its section`() {
    val frame = framesOf(city, shotOf(), 1).single()
    val oneTileOn = framesOf(city, shotOf(column = PLANT_COLUMN + 1), 1).single()

    assertThat(strip(oneTileOn, 0, EDGE - TILE)).isEqualTo(strip(frame, TILE, EDGE - TILE))
  }

  @Test
  fun `shows another part of the map in another section`() {
    val frame = framesOf(city, shotOf(), 1).single()

    assertThat(framesOf(city, shotOf(column = PLANT_COLUMN + 1), 1).single()).isNotEqualTo(frame)
  }

  @Test
  fun `shows the tiles opaque`() {
    val frame = framesOf(city, shotOf(), 1).single()

    assertThat(frame.filterIndexed { index, _ -> index % BYTES_PER_PIXEL == ALPHA }.toSet())
      .containsExactly(OPAQUE)
  }

  @Test
  fun `shows no effect in a city of the classic mode`() {
    val effects = setOf(MapEffect.NIGHT_LOOK)

    assertThat(framesOf(city, shotOf(effects, GameMode.CLASSIC), 1).single())
      .isEqualTo(framesOf(city, shotOf(mode = GameMode.CLASSIC), 1).single())
  }

  @Test
  fun `lets go of its city when it is closed`() {
    assertThat(filmedCity().isReleased).isTrue()
  }

  private fun filmedCity(): ReleaseProbe {
    val filmed = builtCity()
    framesOf(filmed.mapSource, shotOf(), 100)
    return ReleaseProbe(filmed)
  }

  private companion object {
    const val ALPHA = 3
    const val OPAQUE: Byte = -1
  }
}
