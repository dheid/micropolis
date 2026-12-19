package micropolisj.presentation.compose.report

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.dialog.DialogAction
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ReportStatusTest {
  private val close = DialogAction("Close") {}

  @Test
  fun showsTheAddressOfALink() = runComposeUiTest {
    setContent { ReportStatus("Opened", close, link = ReportLink("Later", "https://example.org")) }

    onNodeWithText("https://example.org").assertExists()
  }

  @Test
  fun showsNoLabelWithoutALink() = runComposeUiTest {
    setContent { ReportStatus("Sent", close) }

    onAllNodesWithText("Later").assertCountEquals(0)
  }
}
