package micropolisj.presentation.compose.film

import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.builtCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The first column of the zone without power of the built city. */
private const val ZONE_COLUMN = 29
private const val SECOND = 1000

/** A film shows what its maker tells it of the city between two parts of the film. */
class MapFilmEventsTest {
  private val city = builtCity().mapSource

  /** The frames of a second after [told] was told to a film of [shot]. */
  private fun framesAfter(shot: FilmShot, told: (MapFilm) -> Unit): List<List<Byte>> {
    val frames = ArrayList<List<Byte>>()
    MapFilm(city, shot).use { film ->
      film.roll(1) {}
      told(film)
      film.roll(SECOND) { frames.add(it.toList()) }
    }
    return frames
  }

  @Test
  fun `lets the bolt of a zone without power blink as the city animates`() {
    val zone = shotOf(column = ZONE_COLUMN, framesPerSecond = FEW_FRAMES_PER_SECOND)
    val halfASecond: (MapFilm) -> Unit = { film -> repeat(4) { film.animated(score = 500) } }

    assertThat(framesAfter(zone, halfASecond)).isNotEqualTo(framesAfter(zone) {})
  }

  @Test
  fun `lets fireworks rise over a city that celebrates`() {
    val fireworks = shotOf(setOf(MapEffect.FIREWORKS), framesPerSecond = FEW_FRAMES_PER_SECOND)

    assertThat(framesAfter(fireworks, MapFilm::celebrate)).isNotEqualTo(framesAfter(fireworks) {})
  }

  @Test
  fun `raises dust where something was built`() {
    val feedback = shotOf(setOf(MapEffect.BUILD_FEEDBACK), framesPerSecond = FEW_FRAMES_PER_SECOND)
    val built: (MapFilm) -> Unit = { film ->
      film.built(MicropolisTool.POWERPLANT, CityRect(PLANT_COLUMN, PLANT_ROW, TILES, TILES))
    }

    assertThat(framesAfter(feedback, built)).isNotEqualTo(framesAfter(feedback) {})
  }

  @Test
  fun `colors the map by the mood of the city`() {
    val mood = shotOf(setOf(MapEffect.MOOD_COLORS), framesPerSecond = FEW_FRAMES_PER_SECOND)
    val unhappy: (MapFilm) -> Unit = { film -> film.animated(score = 0) }
    val happy: (MapFilm) -> Unit = { film -> film.animated(score = 1000) }

    assertThat(framesAfter(mood, unhappy).last()).isNotEqualTo(framesAfter(mood, happy).last())
  }
}
