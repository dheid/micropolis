package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.SettingsChoices
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val SCREEN_WIDTH = 1280
private const val SCREEN_HEIGHT = 760
private const val LARGEST_ZOOM = 2f

/**
 * No text of the "Sound and Input" section, which has the most rows, is cut off on a small screen
 * at the largest interface size.
 */
@OptIn(ExperimentalTestApi::class)
class SettingsTextFitTest {
  private lateinit var previous: Locale

  @BeforeEach
  fun rememberLocale() {
    previous = Locale.getDefault()
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.showSoundAndInput(language: Locale) {
    // the names of the choices follow the default locale, as in the game
    Locale.setDefault(language)
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        InterfaceScale(LARGEST_ZOOM) {
          Box(
            Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
              .sizeIn(
                maxWidth = (SCREEN_WIDTH / LARGEST_ZOOM).dp,
                maxHeight = (SCREEN_HEIGHT / LARGEST_ZOOM).dp,
              )
          ) {
            CompositionLocalProvider(LocalGuiLocale provides language) {
              SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
            }
          }
        }
      }
    }
    val section =
      ResourceBundle.getBundle("strings.GuiStrings", language)
        .getString("settings.section.sound_input")
    onNode(hasText(section) and isSelectable()).performClick()
  }

  /** The texts on screen that lose something at the edge of their room. */
  private fun ComposeUiTest.cutTexts(): List<String> =
    onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true,
      )
      .fetchSemanticsNodes()
      // the other sections are measured too, but not placed
      .filter { it.layoutInfo.isPlaced }
      .flatMap { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        layouts.filter(::isCut).map { it.layoutInput.text.text }
      }

  // hasVisualOverflow is no help, because it is true for a text that needs a fraction of a pixel
  private fun isCut(layout: TextLayoutResult): Boolean {
    val widest =
      (0 until layout.lineCount).maxOf { layout.getLineRight(it) - layout.getLineLeft(it) }
    return widest > layout.size.width + 1 || layout.multiParagraph.height > layout.size.height + 1
  }

  private fun cutTextsIn(language: String): List<String> {
    var cut = listOf<String>()
    runComposeUiTest {
      showSoundAndInput(Locale.forLanguageTag(language))
      cut = cutTexts()
    }
    return cut
  }

  @Test
  fun cutsNoTextOffInAnyLanguage() {
    val cut = SettingsChoices.LANGUAGES.filter { it.isNotEmpty() }.flatMap(::cutTextsIn)

    assertThat(cut).isEmpty()
  }
}
