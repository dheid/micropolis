package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The settings dialog as the game opens it knows whether the game draws with a GPU. */
@OptIn(ExperimentalTestApi::class)
class SettingsDialogGpuTest {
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

  private fun ComposeUiTest.openDialog(gpu: Boolean) {
    val host = DialogHost()
    host.gpuRendering = gpu
    showSettingsDialog(host, GameOptions.defaults(), 1f, GameMode.MODERN) {}
    setContent { host.dialogs().single().Content() }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  private fun ComposeUiTest.hintCount(): Int =
    onAllNodesWithText("Drawn More Simply Here", substring = true).fetchSemanticsNodes().size

  @Test
  fun `a dialog of a game that draws with a GPU has no hint about drawing more simply`() =
    runComposeUiTest {
      openDialog(gpu = true)

      assertThat(hintCount()).isZero()
    }

  @Test
  fun `a dialog of a game that draws without a GPU has the hint`() = runComposeUiTest {
    openDialog(gpu = false)

    assertThat(hintCount()).isGreaterThan(0)
  }
}
