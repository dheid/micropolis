package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.LayoutInfo
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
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
private const val NORMAL_ZOOM = 1f
private const val LARGEST_ZOOM = 2f

/**
 * No text of the sections with the most rows and the widest choices is cut off, broken within a
 * word or wider than its control on a small screen at the largest interface size.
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

  private fun ComposeUiTest.show(section: SettingsSection, language: Locale, zoom: Float) {
    // the names of the choices follow the default locale, as in the game
    Locale.setDefault(language)
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        InterfaceScale(zoom) {
          Box(
            Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
              .sizeIn(
                maxWidth = (SCREEN_WIDTH / zoom).dp,
                maxHeight = (SCREEN_HEIGHT / zoom).dp,
              )
          ) {
            CompositionLocalProvider(LocalGuiLocale provides language) {
              SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
            }
          }
        }
      }
    }
    val name = ResourceBundle.getBundle("strings.GuiStrings", language).getString(section.key)
    onNode(hasText(name) and isSelectable()).performClick()
  }

  /** The texts on screen that lose something at the edge of their room or stick out of it. */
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
        layouts.filter { isCut(it) || sticksOut(node.layoutInfo) }.map { it.layoutInput.text.text }
      }

  /** Whether something around the text, as the control it names, ends before the text does. */
  private fun sticksOut(text: LayoutInfo): Boolean =
    generateSequence(text.parentInfo) { it.parentInfo }.any { rightOf(text) > rightOf(it) + 1 }

  private fun rightOf(part: LayoutInfo): Float =
    part.coordinates.positionInRoot().x + part.coordinates.size.width

  // hasVisualOverflow is no help, because it is true for a text that needs a fraction of a pixel
  private fun isCut(layout: TextLayoutResult): Boolean {
    val text = layout.multiParagraph
    return text.intrinsics.minIntrinsicWidth > layout.size.width + 1 ||
      text.height > layout.size.height + 1 ||
      text.didExceedMaxLines
  }

  private fun cutTextsIn(section: SettingsSection, language: String, zoom: Float): List<String> {
    var cut = listOf<String>()
    runSkikoComposeUiTest(Size(SCREEN_WIDTH.toFloat(), SCREEN_HEIGHT.toFloat())) {
      show(section, Locale.forLanguageTag(language), zoom)
      cut = cutTexts()
    }
    return cut.map { "$language: $it" }
  }

  private fun cutTextsInAllLanguages(
    section: SettingsSection,
    zoom: Float = LARGEST_ZOOM,
  ): List<String> =
    SettingsChoices.LANGUAGES.filter { it.isNotEmpty() }.flatMap { cutTextsIn(section, it, zoom) }

  @Test
  fun cutsNoTextOfTheAudioOffInAnyLanguage() {
    assertThat(cutTextsInAllLanguages(SettingsSection.AUDIO)).isEmpty()
  }

  @Test
  fun cutsNoTextOfTheInputOffInAnyLanguage() {
    assertThat(cutTextsInAllLanguages(SettingsSection.INPUT)).isEmpty()
  }

  @Test
  fun cutsNoTextOfTheEffectsOffInAnyLanguage() {
    assertThat(cutTextsInAllLanguages(SettingsSection.EFFECTS)).isEmpty()
  }

  @Test
  fun cutsNoTextOfTheEffectsOffAtTheNormalSize() {
    assertThat(cutTextsInAllLanguages(SettingsSection.EFFECTS, NORMAL_ZOOM)).isEmpty()
  }

  @Test
  fun cutsNoTextOfTheGameOffInAnyLanguage() {
    assertThat(cutTextsInAllLanguages(SettingsSection.GAME)).isEmpty()
  }
}
