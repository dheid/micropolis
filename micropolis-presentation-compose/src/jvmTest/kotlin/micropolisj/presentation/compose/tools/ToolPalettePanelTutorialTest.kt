package micropolisj.presentation.compose.tools

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.function.Consumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.tutorial.LessonFixture
import org.junit.jupiter.api.Test

private val ASKED_FOR =
  SemanticsMatcher("is asked for by the tutorial") { node ->
    node.config
      .getOrElseNullable(SemanticsProperties.StateDescription) { null }
      ?.startsWith("The tutorial asks for this tool") == true
  }

/** The palette of the window while a lesson runs. */
@OptIn(ExperimentalTestApi::class)
class ToolPalettePanelTutorialTest {
  private val lesson = LessonFixture()
  private val panel = ToolPalettePanel(Consumer {}, InterfaceTheme.LIGHT, 1f)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      panel.Content(GraphicsSet.classic(), lesson.tutorial)
    }
  }

  @Test
  fun marksTheToolOfALessonThatBegins() = runComposeUiTest {
    show()

    lesson.start()

    onNode(ASKED_FOR).assertExists()
  }

  @Test
  fun takesTheMarkAwayOnceTheStepIsDone() = runComposeUiTest {
    lesson.start()
    show()

    lesson.complete(1)

    onNode(ASKED_FOR).assertDoesNotExist()
  }
}
