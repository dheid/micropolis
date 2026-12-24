package micropolisj.presentation.compose.map

import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.motion.MonsterSteps
import micropolisj.presentation.client.maplook.motion.TornadoDebris
import micropolisj.presentation.client.particle.ParticleSource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW_PIXELS = 160

/**
 * The map lets the tornado whirl debris and the monster stir the ground, as far as it is allowed.
 */
class CityMapDisasterTest {
  private val tornado = DisasterSprite(SpriteKind.TOR, 64, 64)
  private val monster = DisasterSprite(SpriteKind.GOD, 64, 64 + MonsterSteps.STEP_UNITS)

  private fun stateWith(vararg shown: SpriteView): CityMapState {
    val city = builtCity().mapSource
    val source =
      MapSource(
        city.tiles(),
        city.overlays(),
        { arrayOf(*shown) },
        RecordedEvents(),
        { WindDirection.EAST },
      )
    val state = CityMapState(source, TILE, StoppedTimer)
    state.view.resize(VIEW_PIXELS, VIEW_PIXELS)
    state.particlesRunning = true
    return state
  }

  private fun dotsOf(source: ParticleSource?): Int {
    var dots = 0
    source?.forEach { _, _, _, _ -> dots++ }
    return dots
  }

  /** The dots after the particle layer made a step of [millis]. */
  private fun dotsAfter(state: CityMapState, millis: Int = 50, gpu: Boolean = true): Int {
    val shown = state.particlesToShow(gpu)
    shown?.advance(millis)
    return dotsOf(shown)
  }

  @Test
  fun `whirls the debris around a tornado`() {
    val state = stateWith(tornado)
    state.disasterEffects = true

    assertThat(dotsAfter(state)).isEqualTo(TornadoDebris.DEBRIS)
  }

  @Test
  fun `whirls no debris with the switch off`() {
    val state = stateWith(tornado)

    assertThat(dotsAfter(state)).isZero()
  }

  @Test
  fun `whirls no debris without a GPU`() {
    val state = stateWith(tornado)
    state.disasterEffects = true

    assertThat(dotsAfter(state, gpu = false)).isZero()
  }

  @Test
  fun `raises dust where the monster steps over land`() {
    val state = stateWith(monster)
    state.disasterEffects = true

    assertThat(dotsAfter(state)).isEqualTo(MonsterSteps.DUST_DOTS)
  }

  @Test
  fun `asks for frames while a tornado blows`() {
    val state = stateWith(tornado)
    state.disasterEffects = true

    assertThat(state.disasterInSight()).isTrue()
  }

  @Test
  fun `asks for frames while a monster walks`() {
    val state = stateWith(monster)
    state.disasterEffects = true

    assertThat(state.disasterInSight()).isTrue()
  }

  @Test
  fun `asks for no frame without these sprites`() {
    val state = stateWith(DisasterSprite(SpriteKind.AIR, 64, 80))
    state.disasterEffects = true

    assertThat(state.disasterInSight()).isFalse()
  }

  @Test
  fun `asks for no frame with the switch off`() {
    val state = stateWith(tornado)

    assertThat(state.disasterInSight()).isFalse()
  }
}
