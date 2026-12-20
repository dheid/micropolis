package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

/** Saves the "Sound and Input" section of the settings as a picture for the play check. */
@OptIn(ExperimentalTestApi::class)
class SettingsShotTest {
  @Test
  fun drawsTheSoundAndInputSection() = runComposeUiTest {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
        }
      }
    }
    onNode(hasText("Sound and Input") and isSelectable()).performClick()

    val image = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
    val png = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))
    val shots = File("build/reports/compose-shots").apply { mkdirs() }
    File(shots, "dialog-settings-sound.png").writeBytes(png.bytes)

    assertThat(png.size).isGreaterThan(0)
  }
}
