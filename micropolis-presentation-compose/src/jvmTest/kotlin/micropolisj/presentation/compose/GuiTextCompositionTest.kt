package micropolisj.presentation.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GuiTextCompositionTest {
  @Test
  fun showsTheTextOfTheProvidedLocale() = runComposeUiTest {
    setContent { PerYear(Locale.GERMAN) }

    assertThat(onAllNodesWithText("42/Jahr").fetchSemanticsNodes()).hasSize(1)
  }

  @Test
  fun showsTheTextOfTheDefaultLocaleWithoutProvider() = runComposeUiTest {
    setContent { Text(guiText("per_year", "42")) }

    val expected: String = formatGuiText(Locale.getDefault(), "per_year", arrayOf("42"))
    assertThat(onAllNodesWithText(expected).fetchSemanticsNodes()).hasSize(1)
  }

  @Test
  fun showsTheTextOfTheLocaleThatChangedLater() = runComposeUiTest {
    val locale = mutableStateOf(Locale.ENGLISH)
    setContent { PerYear(locale.value) }

    locale.value = Locale.GERMAN
    waitForIdle()

    assertThat(onAllNodesWithText("42/Jahr").fetchSemanticsNodes()).hasSize(1)
  }
}

@Composable
private fun PerYear(locale: Locale) {
  CompositionLocalProvider(LocalGuiLocale provides locale) {
    Text(guiText("per_year", "42"))
  }
}
