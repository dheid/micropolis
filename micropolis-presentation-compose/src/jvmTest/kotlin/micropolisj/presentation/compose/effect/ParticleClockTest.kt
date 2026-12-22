package micropolisj.presentation.compose.effect

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MILLIS = 1_000_000L

class ParticleClockTest {
  private val clock = ParticleClock()

  @Test
  fun passesNoTimeAtTheFirstFrame() {
    assertThat(clock.millisDue(500 * MILLIS)).isZero()
  }

  @Test
  fun waitsForTheNextBeat() {
    clock.millisDue(0)

    assertThat(clock.millisDue(49 * MILLIS)).isZero()
  }

  @Test
  fun passesTheTimeSinceTheLastUpdate() {
    clock.millisDue(0)
    clock.millisDue(16 * MILLIS)

    assertThat(clock.millisDue(66 * MILLIS)).isEqualTo(66)
  }

  @Test
  fun makesUpNoTimeOfARest() {
    clock.millisDue(0)
    clock.reset()

    assertThat(clock.millisDue(5000 * MILLIS)).isZero()
  }

  @Test
  fun letsTheParticlesNotJumpAfterAStall() {
    clock.millisDue(0)

    assertThat(clock.millisDue(5000 * MILLIS)).isEqualTo(100)
  }
}
