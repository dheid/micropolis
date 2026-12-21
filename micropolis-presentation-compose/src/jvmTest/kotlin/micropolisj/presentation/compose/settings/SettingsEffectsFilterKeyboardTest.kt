package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The filter field of the map effects works with the keyboard and with a screen reader. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsFilterKeyboardTest {
  private lateinit var previous: Locale
  private var cancelled = 0

  @BeforeEach
  fun useEnglish() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.ENGLISH)
    cancelled = 0
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGpuRendering provides true) {
        SettingsContent(
          GameOptions.defaults(),
          onSave = {},
          onCancel = { cancelled++ },
          cityMode = GameMode.MODERN,
        )
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  // the typed text, not the label that the text field also reports as its text
  private fun isEmpty() =
    SemanticsMatcher("has no typed text") {
      it.config.getOrNull(SemanticsProperties.EditableText)?.text.isNullOrEmpty()
    }

  private fun ComposeUiTest.pressEscapeInTheField() {
    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Escape) }
  }

  @Test
  fun hasANameForAScreenReader() = runComposeUiTest {
    show()

    onNode(hasSetTextAction() and hasText("Filter Effects")).assertExists()
  }

  @Test
  fun canBeReachedWithTheKeyboard() = runComposeUiTest {
    show()

    onNode(hasSetTextAction()).assert(isFocusable())
  }

  @Test
  fun escapeClearsTheText() = runComposeUiTest {
    show()
    onNode(hasSetTextAction()).requestFocus()
    onNode(hasSetTextAction()).performTextInput("smog")
    pressEscapeInTheField()

    onNode(hasSetTextAction()).assert(isEmpty())
  }

  @Test
  fun escapeWithTextDoesNotCloseTheDialog() = runComposeUiTest {
    show()
    onNode(hasSetTextAction()).requestFocus()
    onNode(hasSetTextAction()).performTextInput("smog")
    pressEscapeInTheField()

    assertThat(cancelled).isZero()
  }

  @Test
  fun escapeInAnEmptyFieldClosesTheDialog() = runComposeUiTest {
    show()
    onNode(hasSetTextAction()).requestFocus()
    pressEscapeInTheField()

    assertThat(cancelled).isEqualTo(1)
  }
}
