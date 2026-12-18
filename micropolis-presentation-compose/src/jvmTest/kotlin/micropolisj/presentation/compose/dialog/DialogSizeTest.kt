package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import java.util.ResourceBundle
import java.util.concurrent.CompletableFuture
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.askPrompt
import micropolisj.presentation.compose.budget.showBudgetDialog
import micropolisj.presentation.compose.chooseSampleCity
import micropolisj.presentation.compose.chooseScenario
import micropolisj.presentation.compose.newcity.NewCityParts
import micropolisj.presentation.compose.newcity.showNewCityDialog
import micropolisj.presentation.compose.showAboutDialog
import micropolisj.presentation.compose.showSettingsDialog
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val THEME = InterfaceTheme.LIGHT
private const val ZOOM = 2f
private const val SEED = 7L
// the smallest screen of the store quality rules, in pixels
private val SCREEN = DpSize(1280.dp, 800.dp)
// the height of the title bar of the system, which is no part of the content
private const val TITLE_BAR = 32

/**
 * Every dialog at twice the interface size on a screen of 1280 x 800, in French, the language with
 * the longest texts: nothing is cut off that scrolling cannot bring into view, so that every button
 * stays reachable.
 */
@OptIn(ExperimentalTestApi::class)
class DialogSizeTest {
  private val host = DialogHost()
  private val texts = ResourceBundle.getBundle("strings.GuiStrings", Locale.FRENCH)

  private fun lostParts(act: ComposeUiTest.() -> Unit = {}): List<String> {
    val dialog = host.dialogs().last()
    val window = windowSize(dialog.size, ZOOM, SCREEN)
    val content = Size(window.width.value, window.height.value - TITLE_BAR)
    var lost = emptyList<String>()
    runSkikoComposeUiTest(content, Density(1f)) {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.FRENCH) { dialog.Content() }
      }
      act()
      waitForIdle()
      lost = onRoot(useUnmergedTree = true).fetchSemanticsNode().lostParts()
    }
    return lost
  }

  private fun prompt(spec: PromptSpec) {
    askPrompt(
      host,
      spec.title(),
      spec.message(),
      spec.details(),
      texts.getString("main.error_show_stacktrace"),
      spec.buttons(),
      spec.defaultButton(),
      spec.cancelButton(),
      THEME,
      ZOOM,
    )
  }

  @Test
  fun `a prompt fits`() {
    prompt(PromptSpecs(texts).saveChanges())

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `a prompt with unfolded details fits`() {
    prompt(PromptSpecs(texts).unexpectedError("It failed.", "java.io.IOException\n".repeat(40)))

    val lost = lostParts {
      onNodeWithText(texts.getString("main.error_show_stacktrace")).performClick()
    }

    assertThat(lost).isEmpty()
  }

  @Test
  fun `the sample city dialog fits`() {
    chooseSampleCity(host, THEME, ZOOM)

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `the scenario dialog fits`() {
    chooseScenario(host, THEME, ZOOM)

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `the settings dialog fits`() {
    showSettingsDialog(host, GameOptions.defaults(), ZOOM) {}

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `the budget dialog fits`() {
    val city = City(Random(SEED))
    repeat(YEAR_OF_STEPS) { city.simulation.step().animate() }
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)

    showBudgetDialog(host, form, THEME, ZOOM)

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `the about dialog fits`() {
    showAboutDialog(host, THEME, ZOOM) { false }

    assertThat(lostParts()).isEmpty()
  }

  @Test
  fun `the new city dialog fits`() {
    val chooser = NewCityChooser(GeneratedMaps({ City(Random(SEED)) }, {}), 0, true) {}
    val done = CompletableFuture.completedFuture(true)
    val actions = NewCityActions({}, {}, {}, { done }, {})

    showNewCityDialog(host, THEME, ZOOM) {
      NewCityParts(chooser, true, actions, "My City", { done }, { false }) { 0 }
    }

    assertThat(lostParts()).isEmpty()
  }

  private companion object {
    const val YEAR_OF_STEPS = 1000
  }
}
