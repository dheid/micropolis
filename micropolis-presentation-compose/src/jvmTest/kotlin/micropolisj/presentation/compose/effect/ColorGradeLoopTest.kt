package micropolisj.presentation.compose.effect

import kotlinx.coroutines.runBlocking
import micropolisj.presentation.client.maplook.effect.CityMood
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND_NANOS = 1_000_000_000L

/** The shown mood eases toward the target and asks for frames only on the way. */
class ColorGradeLoopTest {
  private val grade = ColorGradeEffect()
  private var frames = 0
  private var nowNanos = 0L

  /** Frames that come every [spacingMillis]. */
  private fun framesEvery(spacingMillis: Long): suspend () -> Long = {
    frames++
    nowNanos += spacingMillis * SECOND_NANOS / 1000
    nowNanos
  }

  @Test
  fun `reaches a near target`() =
    runBlocking<Unit> {
      val target = CityMood.forScore(600)

      easeMood(grade, target, framesEvery(500))

      assertThat(grade.mood).isEqualTo(target)
    }

  @Test
  fun `asks for the first frame and one for each step on the way`() =
    runBlocking<Unit> {
      easeMood(grade, CityMood.forScore(600), framesEvery(500))

      assertThat(frames).isEqualTo(4)
    }

  @Test
  fun `asks for no frame when the target is shown already`() =
    runBlocking<Unit> {
      easeMood(grade, CityMood.NEUTRAL, framesEvery(500))

      assertThat(frames).isZero()
    }

  @Test
  fun `does not jump on a far target in one frame`() =
    runBlocking<Unit> {
      grade.mood = CityMood.forScore(0)
      var first: CityMood? = null
      val next = framesEvery(1000)

      easeMood(grade, CityMood.forScore(1000)) {
        next().also { if (first == null) first = grade.mood }
      }

      assertThat(first).isEqualTo(CityMood.forScore(0))
    }
}
