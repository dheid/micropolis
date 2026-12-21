package micropolisj.presentation.compose.title

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import java.util.concurrent.CountDownLatch
import kotlinx.coroutines.Dispatchers
import micropolisj.gameplay.City
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test

/** The living city behind the welcome dialog: when it appears, what it shows and that it leaves. */
@OptIn(ExperimentalTestApi::class)
class TitleScreenTest {
  private val reading = CountDownLatch(1)
  private var probe: ReleaseProbe? = null

  private val screen =
    TitleScreen(
      { City(Random(1)).also { probe = ReleaseProbe(it) }.mapSource },
      Dispatchers.Unconfined,
    )

  @AfterEach
  fun letTheReaderGo() {
    reading.countDown()
  }

  private fun ComposeUiTest.display(title: TitleScreen = screen, gpu: Boolean = true) = setContent {
    CompositionLocalProvider(
      LocalGuiLocale provides Locale.ENGLISH,
      LocalGpuRendering provides gpu,
    ) {
      Box(Modifier.size(WIDTH.dp, HEIGHT.dp)) { title.Content() }
    }
  }

  @Test
  fun showsNothingBeforeItIsShown() = runComposeUiTest {
    display()

    onAllNodesWithTag("title").assertCountEquals(0)
  }

  @Test
  fun showsTheMapOfTheCityOnceItIsRead() = runComposeUiTest {
    display()

    screen.show(emptySet(), reducedMotion = false, batterySaving = false)
    waitForIdle()

    onAllNodesWithTag("map").assertCountEquals(1)
  }

  @Test
  fun showsNoMapWhileTheCityIsStillRead() = runComposeUiTest {
    val slow =
      TitleScreen(
        {
          reading.await()
          City(Random(1)).mapSource
        },
        Dispatchers.Default,
      )
    display(slow)

    slow.show(emptySet(), reducedMotion = false, batterySaving = false)
    waitForIdle()

    onAllNodesWithTag("map").assertCountEquals(0)
  }

  @Test
  fun hidesTheMapWhenTheDialogCloses() = runComposeUiTest {
    display()
    screen.show(emptySet(), reducedMotion = false, batterySaving = false)
    waitForIdle()

    screen.hide()
    waitForIdle()

    onAllNodesWithTag("map").assertCountEquals(0)
  }

  @Test
  fun releasesTheCityWhenTheDialogCloses() = runComposeUiTest {
    display()
    screen.show(emptySet(), reducedMotion = false, batterySaving = false)
    waitForIdle()

    screen.hide()
    waitForIdle()

    assertThat(probe?.isReleased()).isTrue()
  }

  @Test
  fun showsTheEffectsThePlayerSwitchedOn() = runComposeUiTest {
    display()

    screen.show(setOf(MapEffect.GROUND_VARIATION), reducedMotion = false, batterySaving = false)
    waitForIdle()

    assertThat(screen.shownMap?.groundVariation).isTrue()
  }

  @Test
  fun showsNoMovingEffectWithReducedMotion() = runComposeUiTest {
    display()

    screen.show(setOf(MapEffect.SWAYING_TREES), reducedMotion = true, batterySaving = false)
    waitForIdle()

    assertThat(screen.shownMap?.swayingTrees).isFalse()
  }

  private companion object {
    // small, because every frame runs the map shader for each pixel in the software renderer
    const val WIDTH = 120
    const val HEIGHT = 80
  }
}
