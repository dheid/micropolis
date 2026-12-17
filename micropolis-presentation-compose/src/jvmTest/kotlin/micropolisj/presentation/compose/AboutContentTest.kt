package micropolisj.presentation.compose

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class AboutContentTest {
  private val opened = mutableListOf<String>()
  private val copied = mutableListOf<String>()
  private var closed = false
  private var browserWorks = true

  private fun ComposeUiTest.show() = setContent {
    AboutContent(
      texts = SAMPLE_TEXTS,
      report = "the report",
      onOpen = {
        opened.add(it)
        browserWorks
      },
      onCopy = { copied.add(it) },
      onClose = { closed = true },
      modifier = Modifier.width(480.dp).height(360.dp),
    )
  }

  @Test
  fun everyLinkOpensItsAddress() = runComposeUiTest {
    show()

    SAMPLE_LINKS.forEach { onNodeWithContentDescription(it.description).performClick() }

    assertThat(opened).containsExactlyElementsOf(SAMPLE_LINKS.map { it.address })
  }

  @Test
  fun opensNothingBeforeAClick() = runComposeUiTest {
    show()

    assertThat(opened).isEmpty()
  }

  @Test
  fun copyPassesTheSystemInformation() = runComposeUiTest {
    show()

    onNodeWithText("Copy Version Info").performClick()

    assertThat(copied).containsExactly("the report")
  }

  @Test
  fun confirmsTheCopy() = runComposeUiTest {
    show()

    onNodeWithText("Copy Version Info").performClick()

    onNodeWithText("Copied").assertIsDisplayed()
  }

  @Test
  fun closeButtonCloses() = runComposeUiTest {
    show()

    onNodeWithText("Close").performClick()

    assertThat(closed).isTrue()
  }

  @Test
  fun showsTheAddressWhenNoBrowserStarts() = runComposeUiTest {
    browserWorks = false
    show()

    onNodeWithContentDescription("Manual (Opens in Browser)").performClick()

    onNodeWithText("https://example.org/manual", substring = true)
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun showsTheVersion() = runComposeUiTest {
    show()

    onNodeWithText("Version 2.2.0 (Build abc1234)").assertIsDisplayed()
  }

  @Test
  fun showsTheCreditsInTheirTab() = runComposeUiTest {
    show()

    onNodeWithText("Credits").performClick()

    onNodeWithText("Maintainer: Somebody").assertIsDisplayed()
  }

  @Test
  fun scrollsTheLicensesToTheLastLine() = runComposeUiTest {
    show()
    onNodeWithText("Licenses").performClick()

    onNodeWithText("the very last line", substring = true).performScrollTo().assertIsDisplayed()
  }
}
