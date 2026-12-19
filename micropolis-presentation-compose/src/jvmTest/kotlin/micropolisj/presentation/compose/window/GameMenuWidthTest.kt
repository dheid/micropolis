package micropolisj.presentation.compose.window

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GameMenuWidthTest {
  private val label = "Automatisch zum Ereignis springen, auch wenn der Eintrag sehr lang ist"

  private val menus =
    listOf(
      MenuGroup(
        "Optionen",
        'O',
        listOf(
          MenuCommand(
            label,
            null,
            null,
            CommandKind.CHECK,
            MenuRole.ORDINARY,
            /* selected= */ true,
            /* enabled= */ true,
          ) {}
        ),
      )
    )

  @Test
  fun `the menu grows to show a long entry on one line`() {
    val layouts = mutableListOf<TextLayoutResult>()

    runComposeUiTest {
      setContent { MicropolisTheme(InterfaceTheme.DARK) { MenuBarContent(menus, MenuBarState()) } }
      onNodeWithText("Optionen").performClick()
      onNodeWithText(label, useUnmergedTree = true).performSemanticsAction(
        SemanticsActions.GetTextLayoutResult
      ) {
        it(layouts)
      }
    }

    assertThat(layouts.single().lineCount).isEqualTo(1)
  }
}
