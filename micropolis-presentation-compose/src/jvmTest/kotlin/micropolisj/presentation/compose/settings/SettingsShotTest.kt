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
import micropolisj.presentation.compose.Themed
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Saves the "Sound and Input" section of the settings as pictures for the play check. */
@OptIn(ExperimentalTestApi::class)
class SettingsShotTest {
  private lateinit var previous: Locale

  @BeforeEach
  fun rememberLocale() {
    previous = Locale.getDefault()
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun shoot(
    theme: InterfaceTheme,
    section: String,
    language: Locale,
    music: Boolean,
  ): File {
    // the names of the choices follow the default locale, as in the game
    Locale.setDefault(language)
    val state = if (music) "" else "-music-off"
    val shots = File("build/reports/compose-shots").apply { mkdirs() }
    val file =
      File(shots, "dialog-settings-sound-$language-${theme.name.lowercase(Locale.ROOT)}$state.png")
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides language) {
          Themed(theme, 1f) {
            SettingsContent(GameOptions.defaults().withMusic(music), onSave = {}, onCancel = {})
          }
        }
      }
      onNode(hasText(section) and isSelectable()).performClick()
      val image = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
      file.writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).bytes)
    }
    return file
  }

  @Test
  fun drawsTheSoundAndInputSection() {
    val shots =
      listOf(InterfaceTheme.LIGHT, InterfaceTheme.DARK).flatMap { theme ->
        listOf(
          shoot(theme, "Sound and Input", Locale.ENGLISH, music = true),
          shoot(theme, "Sound and Input", Locale.ENGLISH, music = false),
          shoot(theme, "Ton und Eingabe", Locale.GERMAN, music = true),
          shoot(theme, "Ton und Eingabe", Locale.GERMAN, music = false),
        )
      }

    assertThat(shots).allMatch { it.length() > 0 }
  }
}
