package micropolisj.presentation.compose.tools

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.function.Consumer
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.client.tutorial.ShownStep
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.tutorial.LessonFixture
import org.junit.jupiter.api.Test

private val MARKED =
  SemanticsMatcher("is asked for by the tutorial") { node ->
    node.config
      .getOrElseNullable(SemanticsProperties.StateDescription) { null }
      ?.startsWith("The tutorial asks for this tool") == true
  }

/** Which tool of the palette the current step of the tutorial marks. */
@OptIn(ExperimentalTestApi::class)
class ToolPaletteStepTest {
  private val lesson = LessonFixture().start()

  private fun ComposeUiTest.show(step: ShownStep?) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      ToolPaletteScreen(ToolPaletteModel(Consumer {}), GraphicsSet.classic(), step)
    }
  }

  @Test
  fun marksTheToolOfTheCurrentStep() = runComposeUiTest {
    show(lesson.tutorial.step.orElseThrow())

    onNode(MARKED).assertExists()
  }

  @Test
  fun marksNoToolOnceTheStepIsDone() = runComposeUiTest {
    lesson.complete(1)

    show(lesson.tutorial.step.orElseThrow())

    onNode(MARKED).assertDoesNotExist()
  }

  @Test
  fun marksNoToolWithoutALesson() = runComposeUiTest {
    show(null)

    onNode(MARKED).assertDoesNotExist()
  }
}
