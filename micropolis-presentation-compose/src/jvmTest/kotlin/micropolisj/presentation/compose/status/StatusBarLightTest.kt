package micropolisj.presentation.compose.status

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The segments for the light of the map, left of the speeds. */
@OptIn(ExperimentalTestApi::class)
class StatusBarLightTest {
  private val bar = LightBar()

  @Test
  fun groupsTheSegmentsUnderTheLabel() = runComposeUiTest {
    bar.show(this)

    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
      .filter(hasAnyDescendant(hasContentDescription(ALWAYS_NIGHT)))[0]
      .assertContentDescriptionEquals(LIGHT_GROUP)
  }

  @Test
  fun announcesASegmentAsARadioButton() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
  }

  @Test
  fun exposesTheSelectedSegment() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(BY_CLOCK).assertIsSelected()
  }

  @Test
  fun choosesTheClickedSegment() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_NIGHT).performClick()

    assertThat(bar.chosen.value).isEqualTo(ALWAYS_NIGHT)
  }

  @Test
  fun choosesTheFocusedSegmentWithTheKeyboard() = runComposeUiTest {
    bar.show(this)
    onNodeWithContentDescription(ALWAYS_DAY).requestFocus()

    onNodeWithContentDescription(ALWAYS_DAY).performKeyInput { pressKey(Key.Enter) }

    assertThat(bar.chosen.value).isEqualTo(ALWAYS_DAY)
  }

  @Test
  fun sitsSixteenDpLeftOfTheTrackOfTheSpeeds() = runComposeUiTest {
    bar.show(this)

    val light = onNodeWithContentDescription(LIGHT_GROUP).getUnclippedBoundsInRoot()
    val speeds = onNodeWithContentDescription("Speed").getUnclippedBoundsInRoot()

    // the tracks are padded by 3 dp each, around the nodes of the groups
    assertThat((speeds.left - light.right).value).isEqualTo(16f + 2 * 3f)
  }

  @Test
  fun leavesTheLightOutOfANarrowBar() = runComposeUiTest {
    bar.show(this, width = 800)

    assertThat(onAllNodesWithContentDescription(ALWAYS_DAY).fetchSemanticsNodes()).isEmpty()
  }

  private fun ComposeUiTest.pixels(): PixelMap =
    onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()

  // near the left edge of the segment, inside the fill and beside the icon
  private fun ComposeUiTest.fill(name: String, pixels: PixelMap) =
    onNodeWithContentDescription(name).fetchSemanticsNode().boundsInRoot.let {
      pixels[it.left.toInt() + 5, it.center.y.toInt()]
    }

  @Test
  fun fillsTheSelectedSegmentInEveryTheme() = runComposeUiTest {
    bar.show(this)

    val ratios =
      InterfaceTheme.entries.map {
        bar.theme.value = it
        waitForIdle()
        val pixels = pixels()
        contrastRatio(fill(BY_CLOCK, pixels), fill(ALWAYS_DAY, pixels))
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  @Test
  fun drawsADifferentPictureInEachSegment() = runComposeUiTest {
    bar.chosen.value = ""
    bar.show(this)

    val pictures =
      listOf(BY_CLOCK, ALWAYS_DAY, ALWAYS_NIGHT).map { name ->
        val pixels = onNodeWithContentDescription(name).captureToImage().toPixelMap()
        (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { pixels[x, it] } }
      }

    assertThat(pictures).doesNotHaveDuplicates()
  }

  @Test
  fun showsTheTipOfTheFocusedSegment() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY).requestFocus()
    waitForIdle()

    onNodeWithText(ALWAYS_DAY).assertExists()
  }
}
