package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.status.LANGUAGES
import micropolisj.presentation.compose.tutorial.LessonFixture
import micropolisj.presentation.compose.tutorial.TutorialCard
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val ENGLISH =
  "Build a road" to
    "Choose the road tool and draw a road next to your new residential zone, so that people can " +
      "reach their homes."

private val GERMAN =
  "Eine Straßenverbindung bauen" to
    "Wähle das Straßenwerkzeug und ziehe eine Straße neben deine neue Wohnzone, damit die " +
      "Menschen ihre Wohnungen erreichen."

/**
 * The room that the card of the tutorial leaves its instruction on the map of a window of 1280 x
 * 800 while a notice is open. The sizes are those of the map with its scrollbars in dp.
 */
@OptIn(ExperimentalTestApi::class)
class CardTextRoomTest {
  private val lesson = LessonFixture().start()

  // the title and the text of the sample, or else texts of the language itself, for its script
  private fun ComposeUiTest.show(
    language: String,
    width: Int,
    height: Int,
    sample: Pair<String, String>?,
  ) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.forLanguageTag(language)) {
      val title = sample?.first ?: guiText("tutorial.title")
      val text = sample?.second ?: "${guiText("tutorial.tool")} ".repeat(4).trim()
      shown = text
      Box(Modifier.requiredSize(width.dp, height.dp)) {
        MapWithNotice(
          map = { Box(Modifier.fillMaxSize()) },
          notice = { Box(Modifier.size(1.dp)) },
          tutorial = {
            TutorialCard(
              lesson.tutorial,
              { InterfaceTheme.LIGHT },
              lessonText = { if (it.endsWith(".title")) title else text },
            )
          },
        )
      }
    }
  }

  private var shown = ""

  /** The lines of the instruction that show as a whole, before anything is scrolled. */
  private fun linesInSight(
    language: String,
    width: Int,
    height: Int,
    sample: Pair<String, String>? = null,
  ): Int {
    var lines = 0
    runComposeUiTest {
      show(language, width, height, sample)
      val node = onNodeWithText(shown, useUnmergedTree = true)
      val layout = mutableListOf<TextLayoutResult>()
      node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layout) }
      val visible = node.getBoundsInRoot().bottom - node.getUnclippedBoundsInRoot().top
      lines =
        (0 until layout.first().lineCount).count {
          layout.first().getLineBottom(it) <= visible.value + 0.5f
        }
    }
    return lines
  }

  @Test
  fun showsTwoLinesOfTheInstructionAtOneAndAHalfTimesTheSize() {
    val lines =
      mapOf(
        "en" to linesInSight("en", 336, 424, ENGLISH),
        "de" to linesInSight("de", 336, 424, GERMAN),
      )

    assertThat(lines).allSatisfy { _, count -> assertThat(count).isGreaterThanOrEqualTo(2) }
  }

  @Test
  fun showsTwoLinesOfTheInstructionInEveryLanguageAtAQuarterMoreThanTheSize() {
    val lines = LANGUAGES.associateWith { linesInSight(it, 496, 530) }

    assertThat(lines).allSatisfy { _, count -> assertThat(count).isGreaterThanOrEqualTo(2) }
  }

  @Test
  fun keepsEveryButtonInSightOnALowCard() = runComposeUiTest {
    show("de", 336, 424, GERMAN)

    val clipped =
      listOf("Tutorial beenden", "Zurück", "Schritt überspringen").filter {
        val node = onNodeWithText(it)
        val bounds = node.getBoundsInRoot()
        val whole = node.getUnclippedBoundsInRoot()
        bounds != whole || bounds.bottom > 424.dp || bounds.right > 336.dp
      }

    assertThat(clipped).isEmpty()
  }

  // the map at the size of 100 %, where the card keeps its roomy layout
  @Test
  fun keepsTheWayToEndAmongTheButtonsAtTheNormalSize() = runComposeUiTest {
    show("en", 754, 690, ENGLISH)

    val end = onNodeWithText("End Tutorial").getUnclippedBoundsInRoot()

    assertThat(end.bottom > onNodeWithText("Back").getUnclippedBoundsInRoot().top).isTrue()
  }
}
