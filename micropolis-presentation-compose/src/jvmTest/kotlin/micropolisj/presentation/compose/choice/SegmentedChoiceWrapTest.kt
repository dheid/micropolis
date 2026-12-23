package micropolisj.presentation.compose.choice

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val CHOICES = listOf("Desactivada", "Baja", "Alta", "Personalizada")
private val NARROW = 340.dp
private val WIDE = 600.dp

/** A segmented control whose segments need more room than one line has shows them in several. */
@OptIn(ExperimentalTestApi::class)
class SegmentedChoiceWrapTest {
  private fun ComposeUiTest.show(maxWidth: Dp) = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      SegmentedChoice(CHOICES, "Alta", { it }, "Quality", Modifier.widthIn(max = maxWidth)) {}
    }
  }

  private fun ComposeUiTest.segments(): List<Rect> =
    onAllNodes(isSelectable()).fetchSemanticsNodes().map(::boundsOf)

  // boundsInRoot is no help, because it ends where the control ends
  private fun boundsOf(node: SemanticsNode): Rect = Rect(node.positionInRoot, node.size.toSize())

  @Test
  fun keepsAllSegmentsOnOneLineWhereTheyFit() = runComposeUiTest {
    show(WIDE)

    assertThat(segments().map { it.top }.distinct()).hasSize(1)
  }

  @Test
  fun splitsTheSegmentsIntoEvenLinesWhereTheyDoNotFit() = runComposeUiTest {
    show(NARROW)

    assertThat(segments().groupBy { it.top }.values.map { it.size }).containsExactly(2, 2)
  }

  @Test
  fun keepsEverySegmentInsideTheNarrowControl() = runComposeUiTest {
    show(NARROW)
    val control = boundsOf(onNodeWithContentDescription("Quality").fetchSemanticsNode())

    assertThat(segments()).allMatch { it.right <= control.right && it.bottom <= control.bottom }
  }
}
