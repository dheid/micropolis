package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The legend lists the curves as check boxes beside the plot, clear of the fold arrow above. */
@OptIn(ExperimentalTestApi::class)
class GraphLegendTest {
  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(seededBoard(), InterfaceTheme.LIGHT)
    }
  }

  @Test
  fun aCurveIsACheckBox() = runComposeUiTest {
    show()

    onNodeWithText("Pollution")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
  }

  @Test
  fun putsTheCashFlowBesideResidential() = runComposeUiTest {
    show()
    val residential = onNodeWithText("Residential").fetchSemanticsNode().boundsInRoot
    val cashFlow = onNodeWithText("Cash Flow").fetchSemanticsNode().boundsInRoot

    assertThat(cashFlow.top).isEqualTo(residential.top)
  }

  @Test
  fun keepsTheTopClearForTheFoldArrow() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("10 Years").fetchSemanticsNode().boundsInRoot.top)
      .isGreaterThanOrEqualTo(with(density) { 7.dp.toPx() })
  }
}
