package micropolisj.presentation.compose

import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Thin, translucent scroll bars that still stand out (WCAG 2.2, 1.4.11: 3 : 1). */
@OptIn(ExperimentalTestApi::class)
class ScrollbarStyleTest {
  private fun lowestContrast(): Double =
    InterfaceTheme.entries.minOf {
      val scheme = micropolisColorScheme(it)
      val style = micropolisScrollbarStyle(scheme)
      listOf(style.unhoverColor, style.hoverColor).minOf { thumb ->
        contrastRatio(thumb.compositeOver(scheme.surfaceVariant), scheme.surfaceVariant)
      }
    }

  @Test
  fun isSixDpThick() {
    assertThat(micropolisScrollbarStyle(micropolisColorScheme(InterfaceTheme.LIGHT)).thickness)
      .isEqualTo(6.dp)
  }

  @Test
  fun isTranslucent() {
    assertThat(
        micropolisScrollbarStyle(micropolisColorScheme(InterfaceTheme.DARK)).unhoverColor.alpha
      )
      .isLessThan(1f)
  }

  @Test
  fun theThumbStandsOutFromTheTrackInEveryTheme() {
    assertThat(lowestContrast()).isGreaterThanOrEqualTo(3.0)
  }

  @Test
  fun theThemeGivesItsScrollBarsTheStyle() = runComposeUiTest {
    var shown: ScrollbarStyle? = null
    var expected: ScrollbarStyle? = null
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        shown = LocalScrollbarStyle.current
        expected = micropolisScrollbarStyle(MaterialTheme.colorScheme)
      }
    }
    waitForIdle()

    assertThat(shown).isEqualTo(expected)
  }
}
