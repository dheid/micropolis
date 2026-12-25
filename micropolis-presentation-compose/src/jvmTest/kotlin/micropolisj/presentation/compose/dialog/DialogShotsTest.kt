package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.nio.file.Path
import java.time.Instant
import java.util.Locale
import java.util.Random
import java.util.concurrent.CompletableFuture
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.newcity.RecentCity
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.about.showAboutDialog
import micropolisj.presentation.compose.budget.showBudgetDialog
import micropolisj.presentation.compose.chooseSampleCity
import micropolisj.presentation.compose.chooseScenario
import micropolisj.presentation.compose.newcity.NewCityLesson
import micropolisj.presentation.compose.newcity.NewCityParts
import micropolisj.presentation.compose.newcity.NewCityTutorial
import micropolisj.presentation.compose.newcity.challengeOffer
import micropolisj.presentation.compose.newcity.showNewCityDialog
import micropolisj.presentation.compose.newcity.weeklyOffer
import micropolisj.presentation.compose.prompt.askPrompt
import micropolisj.presentation.compose.publish.HeldServer
import micropolisj.presentation.compose.publish.askPublish
import micropolisj.presentation.compose.publish.publishing
import micropolisj.presentation.compose.settings.showSettingsDialog
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private val SHOTS = File("build/reports/compose-shots")
private val THEME = InterfaceTheme.LIGHT
private const val SEED = 7L
// enough years for the columns of the balance table
private const val YEARS_OF_HISTORY = 2
private const val MAX_STEPS = 100_000
private const val SCREEN_WIDTH = 1920
private const val SCREEN_HEIGHT = 1080
private val SCREEN = DpSize(SCREEN_WIDTH.dp, SCREEN_HEIGHT.dp)

/**
 * Draws every dialog off screen, opened by the function the game opens it with and at the size its
 * window takes (without the title bar of the system), and keeps the pictures as `dialog-*.png` in
 * `build/reports/compose-shots/`, so that dialogs can be looked at without a display.
 */
class DialogShotsTest {
  private val host = DialogHost()

  @TempDir lateinit var folder: Path

  /** Draws the dialog opened last and returns the number of colors in its picture. */
  @OptIn(ExperimentalComposeUiApi::class)
  private fun shoot(name: String): Int {
    val dialog = host.dialogs().last()
    val content: @Composable () -> Unit = {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        DialogFrame(SCREEN, onPreferredSize = {}) { dialog.Content() }
      }
    }
    // the window takes the size of its content, as Dialogs packs it
    val probe = ImageComposeScene(SCREEN_WIDTH, SCREEN_HEIGHT, Density(1f), content = content)
    val size = probe.calculateContentSize()
    probe.close()
    val scene = ImageComposeScene(size.width, size.height, Density(1f), content = content)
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
      spec,
      GuiStrings.STRINGS.getString("main.error_show_stacktrace"),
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
  fun drawsTheUpdateConsent() {
    prompt(
      micropolisj.presentation.client.prompt.ReleasePromptSpecs(GuiStrings.STRINGS).updateConsent()
    )

    assertThat(shoot("update-consent")).isGreaterThan(1)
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
    val chooser =
      NewCityChooser(
        GeneratedMaps({ City(Random(SEED)) }, { GameMode.CLASSIC }, { _, _ -> }, { SEED }),
        0,
        true,
      ) {}
    val done = CompletableFuture.completedFuture(true)
    val actions = NewCityActions({}, {}, {}, { done }, {})

    showNewCityDialog(host, THEME, 1f, { "" }) {
      NewCityParts(
        chooser,
        true,
        actions,
        NewCityTutorial(
          false,
          listOf(NewCityLesson("tutorial.money", false, { City(Random(SEED)).mapSource }) {}),
          0,
        ),
        listOf(RecentCity("My City.cty", "My City", Instant.EPOCH)),
        { done },
        { false },
        weeklyOffer(),
        challengeOffer(),
      ) {
        0
      }
    }

    assertThat(shoot("new-city")).isGreaterThan(1)
  }

  @Test
  fun drawsThePublishDialog() {
    askPublish(host, THEME, 1f, publishing(folder, HeldServer())) {}

    assertThat(shoot("publish")).isGreaterThan(1)
  }
}
