package micropolisj.presentation.compose.film

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** When the frames of a film at 30 frames a second are due. */
class FrameTimesTest {
  private val times = FrameTimes(30)

  @Test
  fun `no frame starts before the film does`() {
    assertThat(times.countBefore(0)).isZero()
  }

  @Test
  fun `the first frame starts with the film`() {
    assertThat(times.countBefore(1)).isEqualTo(1)
  }

  @Test
  fun `thirty frames start within a second`() {
    assertThat(times.countBefore(1000)).isEqualTo(30)
  }

  @Test
  fun `a frame that starts at the end of the time belongs to what follows`() {
    assertThat(times.countBefore(100)).isEqualTo(3)
  }

  @Test
  fun `tells the millisecond a frame starts in`() {
    assertThat(times.millisOf(2)).isEqualTo(66)
  }

  @Test
  fun `tells the start of a frame to the nanosecond`() {
    assertThat(times.nanosOf(2)).isEqualTo(66_666_666)
  }
}
