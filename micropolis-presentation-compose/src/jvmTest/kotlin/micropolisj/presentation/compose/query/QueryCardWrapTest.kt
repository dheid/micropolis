package micropolisj.presentation.compose.query

import androidx.compose.foundation.layout.Column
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
import micropolisj.presentation.client.query.ZoneMeasure
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")
private val MEASURES =
  listOf(
    ZoneMeasure.DENSITY,
    ZoneMeasure.VALUE,
    ZoneMeasure.CRIME,
    ZoneMeasure.POLLUTION,
    ZoneMeasure.GROWTH,
  )

/**
 * The card is wide enough for its words, so that it stays low; the pictures are kept to look at.
 */
@OptIn(ExperimentalTestApi::class)
class QueryCardWrapTest {

  /** The word of each measure at the level [step]. */
  private fun levels(locale: Locale, step: Int): List<ZoneLevel> {
    val labels = ResourceBundle.getBundle("strings.GuiStrings", locale)
    val words = ResourceBundle.getBundle("strings.StatusMessages", locale)
    return MEASURES.mapIndexed { index, measure ->
      val status = index * ZoneLevel.STEPS + step
      ZoneLevel(
        measure,
        labels.getString(measure.labelKey()),
        words.getString("status.$status"),
        step,
      )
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
      ZoneDistrict(district, levels.filter { it.measure() != ZoneMeasure.GROWTH }),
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
    val district =
      ResourceBundle.getBundle("strings.GuiStrings", locale)
        .getString("query.district")
        .replace("{0}", "10")
    var wrapped = listOf<String>()
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides locale) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Column(Modifier.requiredSize(800.dp, 1600.dp)) {
              (1..ZoneLevel.STEPS).forEach {
                QueryCard(answer(levels(locale, it), listOf(), district), {})
              }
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
    val strings = ResourceBundle.getBundle("strings.GuiStrings", Locale.GERMAN)
    val causes =
      listOf("REMOTE_LOCATION", "POLLUTION_DRIFTS_IN").map {
        ZoneExplanation(strings.getString("query.cause.$it"), strings.getString("query.action.$it"))
      }
    val shown = listOf(1, 2, 2, 2, 3).mapIndexed { i, step -> levels(Locale.GERMAN, step)[i] }
    val scene =
      ImageComposeScene(width = 1080, height = 1000, density = Density(2f)) {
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
