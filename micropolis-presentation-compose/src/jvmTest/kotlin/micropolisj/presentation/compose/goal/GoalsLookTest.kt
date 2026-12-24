package micropolisj.presentation.compose.goal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import java.io.File
import java.util.Optional
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.goal.CityGoal
import micropolisj.gameplay.goal.GoalProgress
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.compose.showsFocusRing
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

/** Saves the goals as pictures for the maintainer and checks the focus and what they hold on to. */
@OptIn(ExperimentalTestApi::class)
class GoalsLookTest {
  private fun board(city: City) = GoalBoard(city.settings, { Optional.empty() }, city.cityEvents)

  /** Draws the dialog beside the side panel into a file and returns its size. */
  private fun ComposeUiTest.draw(theme: InterfaceTheme): Int {
    val harness = GoalsHarness(theme)
    harness.goals.restore(
      listOf(
        GoalProgress(CityGoal.RELIABLE_POWER, 3, false, 0, false),
        GoalProgress(CityGoal.BIG_CITY, 0, false, 0, false),
        GoalProgress(CityGoal.FULL_TREASURY, 1, true, 0, false),
      )
    )
    harness.show(this)
    val image = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
    val png = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))
    val shots = File("build/reports/compose-shots").apply { mkdirs() }
    File(shots, "goals-${theme.name.lowercase()}.png").writeBytes(png.bytes)
    return png.size
  }

  @Test
  fun drawsTheGoals() = runComposeUiTest {
    assertThat(draw(InterfaceTheme.LIGHT)).isGreaterThan(0)
  }

  @Test
  fun drawsTheGoalsInTheDarkTheme() = runComposeUiTest {
    assertThat(draw(InterfaceTheme.DARK)).isGreaterThan(0)
  }

  @Test
  fun ringsAFocusedCheckBox() = runComposeUiTest {
    // in the colors of the default theme, which the check of the ring expects
    setContent { GoalsContent(board(City(Random(1))), { _, _ -> }, onClose = {}) }

    assertThat(checkBox("Big City").showsFocusRing()).isTrue()
  }

  @Test
  fun releasesTheReplacedCity() = runComposeUiTest {
    var shown by mutableStateOf<GoalBoard?>(board(City(Random(1))))
    setContent { shown?.let { GoalList(rememberGoalRows(it).value) } }
    waitForIdle()
    val probe = ReleaseProbe(checkNotNull(shown))

    shown = board(City(Random(2)))
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }
}
