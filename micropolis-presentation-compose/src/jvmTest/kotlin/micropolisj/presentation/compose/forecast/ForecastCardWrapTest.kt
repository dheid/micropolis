package micropolisj.presentation.compose.forecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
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
import micropolisj.presentation.client.forecast.Difference
import micropolisj.presentation.client.forecast.FailedPreview
import micropolisj.presentation.client.forecast.FinishedPreview
import micropolisj.presentation.client.forecast.PreviewState
import micropolisj.presentation.client.forecast.RunningPreview
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.card.cardPicture
import micropolisj.presentation.compose.loadGameImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")
private val EVERY_VALUE = FinishedPreview(PLACEMENT, outcome(Difference(12, true)))

/**
 * The words of the card keep to one line in every language; the pictures are kept to look at. The
 * sentence below the table is a paragraph and may take two lines.
 */
@OptIn(ExperimentalTestApi::class)
class ForecastCardWrapTest {

  private fun ComposeUiTest.wrappedTexts(hint: String): List<String> =
    onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true,
      )
      .fetchSemanticsNodes()
      .mapNotNull { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
        text.takeIf { it != hint && layouts.any { layout -> layout.lineCount > 1 } }
      }

  private fun wrapped(language: String): List<String> {
    val locale = Locale.forLanguageTag(language)
    val texts = ResourceBundle.getBundle("strings.GuiStrings", locale)
    val hint =
      texts
        .getString("preview.nothing_built")
        .replace("{0}", texts.getString("menu.options.tool_preview"))
    var wrapped = listOf<String>()
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides locale) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Column(Modifier.requiredSize(800.dp, 1600.dp)) {
              ForecastCard(texts.getString("tool.NUCLEAR.name"), EVERY_VALUE, {}, {})
              ForecastCard(texts.getString("tool.TRAIN_STATION.name"), FINISHED, {}, {})
            }
          }
        }
      }
      wrapped = wrappedTexts(hint)
    }
    return wrapped
  }

  @Test
  fun wrapsNothingInAnyLanguage() {
    assertThat(LANGUAGES.flatMap(::wrapped)).isEmpty()
  }

  @Composable
  private fun German(theme: InterfaceTheme, preview: PreviewState) {
    CompositionLocalProvider(LocalGuiLocale provides Locale.GERMAN) {
      MicropolisTheme(theme) {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
          ForecastCard("Polizei", preview, {}, {}, reducedMotion = preview is RunningPreview) {
            Image(
              loadGameImage("/game-images/icons/icpolflat.png"),
              null,
              Modifier.cardPicture(),
            )
          }
        }
      }
    }
  }

  private fun draw(name: String, theme: InterfaceTheme, preview: PreviewState): Int {
    val scene =
      ImageComposeScene(width = 1360, height = 900, density = Density(2f)) {
        German(theme, preview)
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "forecast-card-$name.png").writeBytes(png)
    return png.size
  }

  @Test
  fun drawsTheCardInGerman() {
    val states =
      mapOf(
        "running" to RunningPreview(PLACEMENT),
        "finished" to EVERY_VALUE,
        "failed" to FailedPreview(PLACEMENT),
      )
    val sizes =
      InterfaceTheme.entries.flatMap { theme ->
        states.map { (name, preview) -> draw("$name-${theme.name.lowercase()}", theme, preview) }
      }

    assertThat(sizes).allMatch { it > 0 }
  }
}
