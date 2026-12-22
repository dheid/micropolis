package micropolisj.presentation.compose.graph

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import micropolisj.gameplay.statistics.ChronicleEvent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LIST = "graph-moments"

/** The popup of the moments takes the room its moments need, up to a limit. */
@OptIn(ExperimentalTestApi::class)
class MomentPopupHeightTest {
  @Test
  fun leavesNoEmptyRoomBelowTwoMoments() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithText("Marked Moments (2)").performClick()

    assertThat(onNodeWithTag(LIST).getBoundsInRoot().height).isBetween(40.dp, 100.dp)
  }

  @Test
  fun scrollsManyMomentsInsteadOfGrowing() = runComposeUiTest {
    val disasters = listOf(ChronicleEvent.TORNADO, ChronicleEvent.FLOOD, ChronicleEvent.EARTHQUAKE)
    val many = Array(18) { disasters[it % disasters.size] to (17 - it) * 25 }
    showPane(momentBoard(*many))

    onNodeWithText("Marked Moments", substring = true).performClick()

    assertThat(onNodeWithTag(LIST).getBoundsInRoot().height).isBetween(150.dp, 240.dp)
  }
}
