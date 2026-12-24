package micropolisj.presentation.compose.photo

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.photo.PhotoMode
import micropolisj.presentation.client.photo.PhotoRegion
import micropolisj.presentation.client.photo.PhotoScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The bar of photo mode with its choices, which work with the mouse and the keyboard alone. */
@OptIn(ExperimentalTestApi::class)
class PhotoBarTest {
  private val mode = PhotoMode().also { it.enter() }
  private var saved = 0

  private fun ComposeUiTest.showBar() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) { PhotoBar(mode) { saved++ } }
    }
  }

  @Test
  fun `saves a picture on the button`() = runComposeUiTest {
    showBar()

    onNodeWithText("Save Picture").performClick()

    assertThat(saved).isEqualTo(1)
  }

  @Test
  fun `leaves photo mode on the close button`() = runComposeUiTest {
    showBar()

    onNodeWithText("Close").performClick()

    assertThat(mode.isActive).isFalse()
  }

  @Test
  fun `chooses the whole map`() = runComposeUiTest {
    showBar()

    onNodeWithText("Whole Map").performClick()

    assertThat(mode.choices.region).isEqualTo(PhotoRegion.WHOLE_MAP)
  }

  @Test
  fun `chooses the scale`() = runComposeUiTest {
    showBar()

    onNodeWithText("4×").performClick()

    assertThat(mode.choices.scale).isEqualTo(PhotoScale.FOUR)
  }

  @Test
  fun `includes the chalk`() = runComposeUiTest {
    showBar()

    onNodeWithText("Include Chalk").performClick()

    assertThat(mode.choices.isWithChalk).isTrue()
  }

  @Test
  fun `shows the text of the last picture`() = runComposeUiTest {
    showBar()

    mode.finishSaving("Saved the picture city.png.")
    waitForIdle()

    onNodeWithText("Saved the picture city.png.").assertExists()
  }

  @Test
  fun `blocks the save button while a picture is written`() = runComposeUiTest {
    showBar()

    mode.startSaving()
    waitForIdle()

    onNodeWithText("Save Picture").assertIsNotEnabled()
  }

  @Test
  fun `enables the save button at first`() = runComposeUiTest {
    showBar()

    onNodeWithText("Save Picture").assertIsEnabled()
  }

  @Test
  fun `adds the caption`() = runComposeUiTest {
    showBar()

    onNodeWithText("Caption").performClick()

    assertThat(mode.choices.isWithCaption).isTrue()
  }
}
