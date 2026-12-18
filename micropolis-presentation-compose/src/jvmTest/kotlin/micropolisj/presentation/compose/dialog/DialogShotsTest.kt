package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import java.util.Random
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
import micropolisj.presentation.client.text.GuiStrings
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
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private val THEME = InterfaceTheme.LIGHT
private const val SEED = 7L
// enough years for the columns of the balance table
private const val YEARS_OF_HISTORY = 2
private const val MAX_STEPS = 100_000

/**
 * Draws every dialog off screen, opened by the function the game opens it with and therefore at its
 * size (without the title bar of the system), and keeps the pictures as `dialog-*.png` in
 * `build/reports/compose-shots/`, so that dialogs can be looked at without a display.
 */
class DialogShotsTest {
  private val host = DialogHost()

  /** Draws the dialog opened last and returns the number of colors in its picture. */
  private fun shoot(name: String): Int {
    val dialog = host.dialogs().last()
    val scene =
      ImageComposeScene(dialog.size.width, dialog.size.height, Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { dialog.Content() }
      }
    try {
      scene.render()
      val image = scene.render()
      SHOTS.mkdirs()
      val png = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))
      File(SHOTS, "dialog-$name.png").writeBytes(png.bytes)
      val bitmap = Bitmap.makeFromImage(image)
      return (0 until bitmap.width)
        .flatMap { x -> (0 until bitmap.height).map { y -> bitmap.getColor(x, y) } }
        .distinct()
        .size
    } finally {
      scene.close()
    }
  }

  private fun prompt(spec: PromptSpec) {
    askPrompt(
      host,
      spec.title(),
      spec.message(),
      spec.details(),
      GuiStrings.STRINGS.getString("main.error_show_stacktrace"),
      spec.buttons(),
      spec.defaultButton(),
      spec.cancelButton(),
      THEME,
      1f,
    )
  }

  @Test
  fun drawsAPrompt() {
    prompt(PromptSpecs(GuiStrings.STRINGS).saveChanges())

    assertThat(shoot("prompt")).isGreaterThan(1)
  }

  @Test
  fun drawsAPromptWithDetails() {
    prompt(PromptSpecs(GuiStrings.STRINGS).unexpectedError("It failed.", "java.io.IOException"))

    assertThat(shoot("prompt-details")).isGreaterThan(1)
  }

  @Test
  fun drawsTheSampleCities() {
    chooseSampleCity(host, THEME, 1f)

    assertThat(shoot("sample-city")).isGreaterThan(1)
  }

  @Test
  fun drawsTheScenarios() {
    chooseScenario(host, THEME, 1f)

    assertThat(shoot("scenario")).isGreaterThan(1)
  }

  @Test
  fun drawsTheSettings() {
    showSettingsDialog(host, GameOptions.defaults(), 1f) {}

    assertThat(shoot("settings")).isGreaterThan(1)
  }

  @Test
  fun drawsTheBudget() {
    val city = City(Random(SEED))
    var steps = 0
    while (city.budget.history.size < YEARS_OF_HISTORY && steps++ < MAX_STEPS) {
      city.simulation.step().animate()
    }
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)

    showBudgetDialog(host, form, THEME, 1f)

    assertThat(shoot("budget")).isGreaterThan(1)
  }

  @Test
  fun drawsAbout() {
    showAboutDialog(host, THEME, 1f) { false }

    assertThat(shoot("about")).isGreaterThan(1)
  }

  @Test
  fun drawsTheNewCityChoice() {
    val chooser = NewCityChooser(GeneratedMaps({ City(Random(SEED)) }, {}), 0, true) {}
    val done = CompletableFuture.completedFuture(true)
    val actions = NewCityActions({}, {}, {}, { done }, {})

    showNewCityDialog(host, THEME, 1f) {
      NewCityParts(chooser, true, actions, "My City", { done }, { false }) { 0 }
    }

    assertThat(shoot("new-city")).isGreaterThan(1)
  }
}
