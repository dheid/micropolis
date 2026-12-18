package micropolisj.presentation.compose.window

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import micropolisj.presentation.client.menu.MenuGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The mnemonic letters of the flat menu bar, underlined while Alt is held. */
// the factory of key events is the only way to make one without a window
@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class MenuBarMnemonicsTest {
  private val menus = listOf(MenuGroup("Game", 'G', listOf()), MenuGroup("Options", 'p', listOf()))

  private val state = MenuBarState()

  private fun key(
    key: Key,
    type: KeyEventType = KeyEventType.KeyDown,
    alt: Boolean = false,
    ctrl: Boolean = false,
  ) = state.track(KeyEvent(key, type, isAltPressed = alt, isCtrlPressed = ctrl))

  private fun underlinesOf(label: String): List<AnnotatedString.Range<SpanStyle>> {
    var styles: List<AnnotatedString.Range<SpanStyle>> = listOf()
    runComposeUiTest {
      setContent { MenuBarContent(menus, state) }
      styles =
        onNodeWithText(label).fetchSemanticsNode().config[SemanticsProperties.Text].flatMap {
          it.spanStyles
        }
    }
    return styles
  }

  @Test
  fun `holding alt underlines the mnemonic of a menu`() {
    key(Key.AltLeft, alt = true)

    assertThat(underlinesOf("Options"))
      .containsExactly(
        AnnotatedString.Range(SpanStyle(textDecoration = TextDecoration.Underline), 1, 2)
      )
  }

  @Test
  fun `without alt no letter is underlined`() {
    assertThat(underlinesOf("Game")).isEmpty()
  }

  @Test
  fun `releasing alt hides the mnemonics`() {
    key(Key.AltLeft, alt = true)

    key(Key.AltLeft, KeyEventType.KeyUp)

    assertThat(state.mnemonicsShown).isFalse()
  }

  @Test
  fun `alt with ctrl, which is AltGr on Windows, shows no mnemonics`() {
    key(Key.AltRight, alt = true, ctrl = true)

    assertThat(state.mnemonicsShown).isFalse()
  }

  @Test
  fun `leaving the window hides the mnemonics`() {
    key(Key.AltLeft, alt = true)

    state.hideMnemonics()

    assertThat(state.mnemonicsShown).isFalse()
  }
}
