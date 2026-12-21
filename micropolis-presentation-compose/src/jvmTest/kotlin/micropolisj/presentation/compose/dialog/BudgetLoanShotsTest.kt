package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.budget.showBudgetDialog
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")
private const val SEED = 7L
private const val SCREEN_SIZE = 4000
private const val WEEKS_OF_INTEREST = 60
private const val DEBT = 3_000
private val SCREEN = DpSize(SCREEN_SIZE.dp, SCREEN_SIZE.dp)

/**
 * Draws the budget window with the loan section off screen, as the game opens it, and keeps the
 * pictures as `budget-loan-*.png` in `build/reports/compose-shots/`; the height of a picture is the
 * height of the window.
 */
class BudgetLoanShotsTest {
  private val host = DialogHost()
  private val city = City(Random(SEED))

  private fun modern(ruleOn: Boolean) {
    city.settings.setMode(GameMode.MODERN)
    city.settings.switchRule(CityRule.MUNICIPAL_LOAN, ruleOn)
  }

  private fun withDebt() {
    modern(ruleOn = true)
    city.budget.loan.borrow(DEBT)
    repeat(WEEKS_OF_INTEREST) { city.simulation.step().animate() }
  }

  /** Draws the window of the city at the interface size [zoom] and returns its height. */
  @OptIn(ExperimentalComposeUiApi::class)
  private fun shoot(name: String, zoom: Float): Int {
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)
    showBudgetDialog(host, form, InterfaceTheme.LIGHT, zoom)
    val dialog = host.dialogs().last()
    val content: @Composable () -> Unit = {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        DialogFrame(SCREEN, onPreferredSize = {}) { dialog.Content() }
      }
    }
    val probe = ImageComposeScene(SCREEN_SIZE, SCREEN_SIZE, Density(1f), content = content)
    val size = probe.calculateContentSize()
    probe.close()
    val scene = ImageComposeScene(size.width, size.height, Density(1f), content = content)
    try {
      scene.render()
      val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG))
      SHOTS.mkdirs()
      File(SHOTS, "budget-loan-$name.png").writeBytes(png.bytes)
      return size.height
    } finally {
      scene.close()
    }
  }

  @Test
  fun theSectionMakesTheWindowTaller() {
    city.settings.setMode(GameMode.CLASSIC)
    val without = shoot("classic", 1f)
    modern(ruleOn = true)

    assertThat(shoot("no-debt", 1f)).isGreaterThan(without)
  }

  @Test
  fun aDebtShowsTheSectionWithTheRuleOff() {
    modern(ruleOn = false)
    val without = shoot("rule-off", 1f)
    withDebt()
    modern(ruleOn = false)

    assertThat(shoot("rule-off-debt", 1f)).isGreaterThan(without)
  }

  @Test
  fun theLargestInterfaceSizeDrawsTheWholeWindow() {
    withDebt()

    assertThat(shoot("debt-largest", LARGEST_INTERFACE_SIZE)).isGreaterThan(shoot("debt", 1f))
  }
}
