package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.EffectListHeight
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val SMALL_SCREEN = 340
private const val TALL_SCREEN = 1000

/** The list of the effects takes the height the screen leaves the dialog. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsHeightTest {
  private lateinit var previous: Locale

  @BeforeEach
  fun useEnglish() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.listHeight(screenHeight: Int): Dp {
    setContent {
      Box(
        Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
          .sizeIn(
            maxWidth = 10_000.dp,
            maxHeight = with(LocalDensity.current) { screenHeight.toDp() },
          )
      ) {
        SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
    return onNodeWithTag("effects").getUnclippedBoundsInRoot().height
  }

  @Test
  fun `a tall screen gives the list more than the least height`() = runComposeUiTest {
    assertThat(listHeight(TALL_SCREEN).value).isGreaterThan(EffectListHeight.MINIMUM.toFloat())
  }

  @Test
  fun `a small screen keeps the list at the least height`() = runComposeUiTest {
    assertThat(listHeight(SMALL_SCREEN).value).isEqualTo(EffectListHeight.MINIMUM.toFloat())
  }
}
