package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.about.showAboutDialog
import micropolisj.presentation.compose.prompt.askPrompt
import micropolisj.presentation.compose.settings.showSettingsDialog
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

private val MODE_SHOTS = File("build/reports/compose-shots/modes")
private val MODE_SCREEN = DpSize(1280.dp, 800.dp)
private val THEMES = listOf(InterfaceTheme.LIGHT, InterfaceTheme.DARK)

/**
 * Draws the other states of the dialogs – the tabs of About, the sections of the settings and the
 * kinds of prompts – in the light and the dark theme as PNG files in
 * `build/reports/compose-shots/modes/`, so that they can be looked at without a display.
 */
@OptIn(ExperimentalTestApi::class)
class DialogModeShotsTest {
  private val specs = PromptSpecs(GuiStrings.STRINGS)

  /** Opens a dialog with [open], clicks [tab] if given, draws it and returns the file. */
  private fun shoot(name: String, tab: String?, open: (DialogHost, InterfaceTheme) -> Unit) =
    THEMES.map { theme ->
      val file = File(MODE_SHOTS, "$name-${theme.name.lowercase(Locale.ROOT)}.png")
      runComposeUiTest {
        val host = DialogHost()
        open(host, theme)
        val dialog = host.dialogs().last()
        setContent {
          CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
            DialogFrame(MODE_SCREEN, onPreferredSize = {}) { dialog.Content() }
          }
        }
        if (tab != null) onNodeWithText(tab).performSemanticsAction(SemanticsActions.OnClick)
        write(file)
      }
      file
    }

  private fun ComposeUiTest.write(file: File) {
    val bitmap = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage()
    val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)
    MODE_SHOTS.mkdirs()
    file.writeBytes(checkNotNull(png).bytes)
  }

  private fun prompt(spec: PromptSpec): (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
    askPrompt(host, spec, GuiStrings.STRINGS.getString("main.error_show_stacktrace"), theme, 1f)
  }

  private fun settings(): (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
    showSettingsDialog(host, GameOptions.defaults().withTheme(theme), 1f) {}
  }

  @Test
  fun drawsTheTabsOfAbout() {
    val about: (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
      showAboutDialog(host, theme, 1f) { false }
    }

    val files = listOf("Info", "Credits", "Licenses").flatMap { shoot("about-$it", it, about) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsTheSectionsOfTheSettings() {
    // the game section shows first, so it needs no click
    val sections = listOf("Display", "Comfort and Access", "Sound and Input")

    val files =
      shoot("settings-Game", null, settings()) +
        sections.flatMap { shoot("settings-${it.replace(' ', '-')}", it, settings()) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsTheKindsOfPrompts() {
    val kinds =
      mapOf(
        "save-changes" to specs.saveChanges(),
        "replace-city" to specs.replaceCity("Kobe.cty"),
        "demolition" to specs.demolition(),
        "shutdown" to specs.shutdown(),
        "information" to specs.information("Scenario", "Reach a population of 50,000."),
        "plain-error" to specs.plainError("Cannot open the file."),
      )

    val files = kinds.flatMap { (name, spec) -> shoot("prompt-$name", null, prompt(spec)) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }
}
