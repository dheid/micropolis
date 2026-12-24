package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneExplanation
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")
private val MEASURES = listOf("density", "value", "crime", "pollution", "growth")

/**
 * The card is wide enough for its words, so that it stays low; the pictures are kept to look at.
 */
@OptIn(ExperimentalTestApi::class)
class QueryCardWrapTest {

  /** Every word of every measure, four for each. */
  private fun allLevels(locale: Locale): List<ZoneLevel> {
    val labels = ResourceBundle.getBundle("strings.GuiStrings", locale)
    val words = ResourceBundle.getBundle("strings.StatusMessages", locale)
    return MEASURES.flatMapIndexed { measure, key ->
      (1..ZoneLevel.STEPS).map { step ->
        val status = measure * ZoneLevel.STEPS + step
        ZoneLevel(labels.getString("query.$key"), words.getString("status.$status"), step, false)
      }
    }
  }

  private fun answer(levels: List<ZoneLevel>, causes: List<ZoneExplanation>, district: String) =
    ZoneAnswer(
      4,
      3,
      "",
      levels,
      causes,
      listOf(),
      listOf(),
      "",
      ZoneDistrict(district, levels),
    )

  private fun ComposeUiTest.wrappedTexts(): List<String> =
    onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true,
      )
      .fetchSemanticsNodes()
      .mapNotNull { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
        text.takeIf { layouts.any { it.lineCount > 1 } }
      }

  private fun wrappedLevels(language: String): List<String> {
    val locale = Locale.forLanguageTag(language)
    var wrapped = listOf<String>()
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides locale) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Box(Modifier.requiredSize(800.dp, 1200.dp)) {
              QueryCard(answer(allLevels(locale), listOf(), ""), {})
            }
          }
        }
      }
      wrapped = wrappedTexts()
    }
    return wrapped
  }

  @Test
  fun wrapsNoLevelInAnyLanguage() {
    assertThat(LANGUAGES.flatMap(::wrappedLevels)).isEmpty()
  }

  @Test
  fun drawsTheCardOfAHomeInGerman() {
    val levels = allLevels(Locale.GERMAN)
    val strings = ResourceBundle.getBundle("strings.GuiStrings", Locale.GERMAN)
    val causes =
      listOf("REMOTE_LOCATION", "POLLUTION_DRIFTS_IN").map {
        ZoneExplanation(strings.getString("query.cause.$it"), strings.getString("query.action.$it"))
      }
    val shown = listOf(0, 5, 9, 13, 18).map(levels::get)
    val scene =
      ImageComposeScene(width = 920, height = 1000, density = Density(2f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.GERMAN) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            QueryCard(answer(shown, causes, "Stadtteil 2"), {})
          }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "query-card-german.png").writeBytes(png)

    assertThat(png).isNotEmpty()
  }
}
