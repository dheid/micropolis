package micropolisj.presentation.compose.settings

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The settings dialog lets whoever shows it play a sample of the effects. */
@OptIn(ExperimentalTestApi::class)
class SettingsDialogEffectsTest {
  private val host = DialogHost()
  private val sampled = mutableListOf<Int>()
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

  @Test
  fun handsOverTheVolumeThatWasChosen() = runComposeUiTest {
    showSettingsDialog(host, GameOptions.defaults(), 1f, onEffectsSample = { sampled.add(it) }) {}
    setContent { host.dialogs().singleOrNull()?.Content() }
    onNode(hasText("Sound and Input") and isSelectable()).performClick()
    val slider = onNode(hasContentDescription("Effects Volume"))

    slider.requestFocus()
    slider.performKeyInput { pressKey(Key.DirectionLeft) }

    assertThat(sampled).containsExactly(79)
  }
}
