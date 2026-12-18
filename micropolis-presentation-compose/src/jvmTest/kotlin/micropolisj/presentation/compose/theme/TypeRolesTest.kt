package micropolisj.presentation.compose.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme as ThemeOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class TypeRolesTest {
  private fun shown(role: (TypeRoles) -> TextStyle): TextStyle {
    var style = TextStyle.Default
    runComposeUiTest {
      setContent { ThemeOf(InterfaceTheme.LIGHT) { style = role(MicropolisTheme.type) } }
      waitForIdle()
    }
    return style
  }

  @Test
  fun noRoleIsSmallerThan16Sp() {
    val sizes =
      listOf(
          shown { it.heading },
          shown { it.section },
          shown { it.body },
          shown { it.value },
          shown { it.caption },
          shown { it.label },
        )
        .map { it.fontSize.value }

    assertThat(sizes).allMatch { it >= 16f }
  }

  @Test
  fun aSectionHeaderIsSemiBold() {
    assertThat(shown { it.section }.fontWeight).isEqualTo(FontWeight.SemiBold)
  }

  @Test
  fun aDialogHeadingIsSemiBold() {
    assertThat(shown { it.heading }.fontWeight).isEqualTo(FontWeight.SemiBold)
  }

  @Test
  fun aControlLabelKeepsCompactRowsOf20Sp() {
    assertThat(shown { it.label }.lineHeight.value).isEqualTo(20f)
  }

  @Test
  fun valuesUseTabularFigures() {
    assertThat(shown { it.value }.fontFeatureSettings).isEqualTo("tnum")
  }

  @Test
  fun captionsUseTheVariantTextColor() = runComposeUiTest {
    var caption = TextStyle.Default
    var variant = androidx.compose.ui.graphics.Color.Unspecified
    setContent {
      ThemeOf(InterfaceTheme.DARK) {
        caption = MicropolisTheme.type.caption
        variant = MaterialTheme.colorScheme.onSurfaceVariant
      }
    }
    waitForIdle()

    assertThat(caption.color).isEqualTo(variant)
  }
}
