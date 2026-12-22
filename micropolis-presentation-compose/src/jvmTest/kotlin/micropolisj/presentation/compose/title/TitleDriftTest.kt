package micropolisj.presentation.compose.title

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import kotlinx.coroutines.Dispatchers
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.Curtain
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The view over the title city drifts slowly, and stands still when the picture should. */
@OptIn(ExperimentalTestApi::class)
class TitleDriftTest {
  private val screen = TitleScreen({ City(Random(1)).mapSource }, Dispatchers.Unconfined)

  /** The place of the view after [first] and after [second] more milliseconds. */
  private fun ComposeUiTest.originsAfter(
    first: Long,
    second: Long,
    gpu: Boolean = true,
    reduced: Boolean = false,
    watched: Boolean = true,
  ): Pair<Int, Int> {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu,
      ) {
        // the test looks at the view and at no pixel
        Box(Modifier.size(60.dp, 40.dp).then(Curtain().modifier)) { screen.Content() }
      }
    }
    screen.watched = watched
    screen.show(emptySet(), reduced, batterySaving = false)
    mainClock.advanceTimeBy(first)
    val view = checkNotNull(screen.shownMap).view
    val before = view.originX + view.originY * ROW
    mainClock.advanceTimeBy(second)
    return before to view.originX + view.originY * ROW
  }

  @Test
  fun movesTheViewOverTime() = runComposeUiTest {
    val (before, after) = originsAfter(WARM_UP, LATER)

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun keepsTheViewStillWithReducedMotion() = runComposeUiTest {
    val (before, after) = originsAfter(WARM_UP, LATER, reduced = true)

    assertThat(after).isEqualTo(before)
  }

  @Test
  fun keepsTheViewStillWithoutAGpu() = runComposeUiTest {
    val (before, after) = originsAfter(WARM_UP, LATER, gpu = false)

    assertThat(after).isEqualTo(before)
  }

  @Test
  fun keepsTheViewStillWhileNobodyWatches() = runComposeUiTest {
    val (before, after) = originsAfter(WARM_UP, LATER, watched = false)

    assertThat(after).isEqualTo(before)
  }

  private companion object {
    const val WARM_UP = 200L
    const val LATER = 1_000L
    /** Large enough that the two origins cannot be mixed up. */
    const val ROW = 100_000
  }
}
