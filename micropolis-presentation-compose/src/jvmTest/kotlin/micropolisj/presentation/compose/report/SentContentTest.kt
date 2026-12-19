package micropolisj.presentation.compose.report

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SentContentTest {
  private val clicks = mutableListOf<String>()

  private fun ComposeUiTest.show(withPicture: Boolean = true) = setContent {
    SentContent(
      SentTexts("Opened", "Later", "https://example.org/x", "Copy Link", "Copy Picture", "Close"),
      onCopyLink = { clicks.add("link") },
      onCopyPicture = if (withPicture) ({ clicks.add("picture") }) else null,
      onClose = { clicks.add("close") },
    )
  }

  @Test
  fun showsTheLink() = runComposeUiTest {
    show()

    onNodeWithText("https://example.org/x").assertExists()
  }

  @Test
  fun copiesTheLinkAndThePictureAndCloses() = runComposeUiTest {
    show()

    onNodeWithText("Copy Link").performClick()
    onNodeWithText("Copy Picture").performClick()
    onNodeWithText("Close").performClick()

    assertThat(clicks).containsExactly("link", "picture", "close")
  }

  @Test
  fun offersNoPictureWithoutOne() = runComposeUiTest {
    show(withPicture = false)

    onAllNodesWithText("Copy Picture").assertCountEquals(0)
  }
}
