package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The sections that are only measured are out of reach for the player. */
@OptIn(ExperimentalTestApi::class)
class SettingsHiddenSectionsTest {
  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
    }
  }

  @Test
  fun aScreenReaderFindsOnlyTheRowsOfTheChosenSection() = runComposeUiTest {
    show()

    onNodeWithText("Vehicles on the Mini Map").assertDoesNotExist()
  }

  @Test
  fun theKeyboardReachesNoHiddenRow() = runComposeUiTest {
    show()
    waitForIdle()

    val visited = mutableSetOf<String>()
    repeat(40) {
      onRoot().performKeyInput { pressKey(Key.Tab) }
      waitForIdle()
      // a focused row without semantics is a hidden one
      val focused = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()
      visited.add(
        focused?.let { it.config.getOrNull(SemanticsProperties.Text).toString() } ?: HIDDEN
      )
    }

    assertThat(visited).contains("[Allow Undo]").doesNotContain(HIDDEN)
  }

  private companion object {
    const val HIDDEN = "hidden"
  }
}
