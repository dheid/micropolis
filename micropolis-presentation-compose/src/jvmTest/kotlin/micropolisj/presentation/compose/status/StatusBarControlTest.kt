package micropolisj.presentation.compose.status

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FUNDS = "Funds $1"

private val TEXTS =
  StatusTexts(
    cityName = "",
    cityRank = "Metropolis · Easy",
    dateLabel = "Date",
    date = "Jan 1900",
    fundsLabel = "Funds",
    funds = "$1",
    fundsDescription = FUNDS,
    cashFlowLabel = "Last Year",
    cashFlow = "$0",
    cashFlowDescription = "Change",
    populationLabel = "Population",
    population = "1",
    openBudget = "Open the Budget",
    speedLabel = "Speed",
    slots = StatusSlots(listOf("Jan 1900"), listOf("$1"), listOf("$0"), listOf("1")),
  )

@OptIn(ExperimentalTestApi::class)
class StatusBarControlTest {
  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      StatusBarContent(TEXTS, listOf(SpeedChoice("Fast", 2, false) {})) {}
    }
  }

  // just inside the outline, left of the value
  private fun ComposeUiTest.fill(): Color {
    val pixels = onNodeWithContentDescription(FUNDS).captureToImage().toPixelMap()
    return pixels[3, pixels.height / 2]
  }

  private fun ComposeUiTest.tipsAfterFocusing(description: String): Int {
    show()
    onNodeWithContentDescription(description).requestFocus()
    waitForIdle()
    return onAllNodesWithText(if (description == FUNDS) "Open the Budget" else description)
      .fetchSemanticsNodes()
      .size
  }

  @Test
  fun announcesTheFundsAsAButton() = runComposeUiTest {
    show()

    onNodeWithContentDescription(FUNDS)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
  }

  @Test
  fun letsTheBarShowBehindTheFunds() = runComposeUiTest {
    show()

    assertThat(fill()).isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surfaceContainer)
  }

  @Test
  fun writesTheFundsInTheAccentColor() = runComposeUiTest {
    show()
    val pixels = onNodeWithContentDescription(FUNDS).captureToImage().toPixelMap()
    val colors =
      (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { pixels[x, it] } }

    assertThat(colors).contains(micropolisColorScheme(InterfaceTheme.LIGHT).primary)
  }

  @Test
  fun fillsTheFundsUnderThePointer() = runComposeUiTest {
    show()

    onNodeWithContentDescription(FUNDS).performMouseInput { moveTo(center) }

    assertThat(fill()).isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surfaceVariant)
  }

  @Test
  fun fillsThePressedFundsDifferently() = runComposeUiTest {
    show()

    onNodeWithContentDescription(FUNDS).performMouseInput {
      moveTo(center)
      press()
    }

    val scheme = micropolisColorScheme(InterfaceTheme.LIGHT)
    assertThat(fill()).isNotIn(scheme.surfaceVariant, scheme.surfaceContainer)
  }

  @Test
  fun showsTheTipOfTheFocusedFunds() = runComposeUiTest {
    assertThat(tipsAfterFocusing(FUNDS)).isEqualTo(1)
  }

  @Test
  fun showsTheTipOfTheFocusedSpeed() = runComposeUiTest {
    assertThat(tipsAfterFocusing("Fast")).isEqualTo(1)
  }
}
