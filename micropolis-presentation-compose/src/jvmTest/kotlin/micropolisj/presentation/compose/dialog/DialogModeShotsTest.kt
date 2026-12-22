package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.DemolitionWarning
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

internal val MODE_SHOTS = File("build/reports/compose-shots/modes")
private val MODE_SCREEN = DpSize(1280.dp, 800.dp)
internal val SHOT_THEMES = listOf(InterfaceTheme.LIGHT, InterfaceTheme.DARK)
private val DETAILS_LABEL = GuiStrings.STRINGS.getString("main.error_show_stacktrace")

/**
 * Draws the other states of the dialogs – the tabs of About, the sections and open lists of the
 * settings and the kinds of prompts – in the light and the dark theme as PNG files in
 * `build/reports/compose-shots/modes/`, so that they can be looked at without a display. A popup is
 * a root of its own, so an open list is written as a second file `-popup`.
 */
@OptIn(ExperimentalTestApi::class)
class DialogModeShotsTest {
  private val specs = PromptSpecs(GuiStrings.STRINGS)

  /** Opens a dialog with [open], does [act] on it, draws it and returns the files. */
  private fun shoot(
    name: String,
    open: (DialogHost, InterfaceTheme) -> Unit,
    act: ComposeUiTest.() -> Unit = {},
  ) = SHOT_THEMES.flatMap { theme ->
    val file = "$name-${theme.name.lowercase(Locale.ROOT)}"
    var files = listOf<File>()
    runComposeUiTest {
      val host = DialogHost()
      open(host, theme)
      val dialog = host.dialogs().last()
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          DialogFrame(MODE_SCREEN, onPreferredSize = {}) { dialog.Content() }
        }
      }
      act()
      files = writeRoots(file)
    }
    files
  }

  private fun prompt(spec: PromptSpec): (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
    askPrompt(host, spec, DETAILS_LABEL, theme, 1f)
  }

  private fun settings(): (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
    showSettingsDialog(host, GameOptions.defaults().withTheme(theme), 1f) {}
  }

  private fun click(text: String): ComposeUiTest.() -> Unit = {
    onNodeWithText(text).performSemanticsAction(SemanticsActions.OnClick)
  }

  @Test
  fun drawsTheTabsOfAbout() {
    val about: (DialogHost, InterfaceTheme) -> Unit = { host, theme ->
      showAboutDialog(host, theme, 1f) { false }
    }

    val files =
      listOf("Info", "Credits", "Licenses").flatMap { shoot("about-$it", about, click(it)) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsTheSectionsOfTheSettings() {
    // the game section shows first, so it needs no click
    val sections = listOf("Display", "Comfort and Access", "Sound and Input")

    val files =
      shoot("settings-Game", settings()) +
        sections.flatMap { shoot("settings-${it.replace(' ', '-')}", settings(), click(it)) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsTheOpenListsOfTheSettings() {
    val opened =
      listOf(
        "Display" to "Language",
        "Display" to "Interface Size (After Restart)",
        "Display" to "Zoom",
        "Sound and Input" to "Scroll Wheel and Two Fingers",
      )

    val files = opened.flatMap { (section, list) ->
      shoot("settings-list-${list.substringBefore(' ')}", settings()) {
        click(section)()
        onNodeWithContentDescription(list, substring = true)
          .performSemanticsAction(SemanticsActions.OnClick)
      }
    }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsTheKindsOfPrompts() {
    val kinds =
      mapOf(
        "save-changes" to specs.saveChanges(),
        "replace-city" to specs.replaceCity("Kobe.cty"),
        "demolition" to specs.demolition(DemolitionWarning(18, false)),
        "shutdown" to specs.shutdown(),
        "information" to specs.information("Scenario", "Reach a population of 50,000."),
        "plain-error" to specs.plainError("Cannot open the file."),
      )

    val files = kinds.flatMap { (name, spec) -> shoot("prompt-$name", prompt(spec)) }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }

  @Test
  fun drawsAnErrorWithItsDetailsOpen() {
    val trace =
      (1..30).joinToString("\n", "java.io.IOException: Cannot read city file Kobe.cty\n") {
        "\tat micropolisj.gameplay.persistence.CityFile.read(CityFile.java:$it)"
      }
    val error = specs.unexpectedError("The city could not be loaded.", trace)

    val files =
      shoot("prompt-error-details", prompt(error)) {
        onNodeWithContentDescription(DETAILS_LABEL, substring = true)
          .performSemanticsAction(SemanticsActions.OnClick)
      }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }
}

/** Writes every root of the test, the window and its popups, and returns the files. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.writeRoots(name: String): List<File> {
  MODE_SHOTS.mkdirs()
  val roots = onAllNodes(SemanticsMatcher("root") { it.isRoot })
  return roots.fetchSemanticsNodes().indices.map { index ->
    val bitmap = roots[index].captureToImage()
    val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)
    val file = File(MODE_SHOTS, if (index == 0) "$name.png" else "$name-popup.png")
    file.writeBytes(checkNotNull(png).bytes)
    file
  }
}
