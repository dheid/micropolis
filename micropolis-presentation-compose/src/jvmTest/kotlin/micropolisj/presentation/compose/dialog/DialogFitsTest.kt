package micropolisj.presentation.compose.dialog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.askPrompt
import micropolisj.presentation.compose.chooseSampleCity
import micropolisj.presentation.compose.chooseScenario
import micropolisj.presentation.compose.showAboutDialog
import micropolisj.presentation.compose.showSettingsDialog
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Every dialog takes the size of its content, and at the largest interface size on a small screen
 * its content scrolls while its buttons stay in view.
 */
@OptIn(ExperimentalTestApi::class)
class DialogFitsTest {
  private val host = DialogHost()

  private fun prompt(spec: PromptSpec) {
    askPrompt(
      host,
      spec.title(),
      spec.message(),
      spec.details(),
      GuiStrings.STRINGS.getString("main.error_show_stacktrace"),
      spec.buttons(),
      spec.defaultButton(),
      spec.cancelButton(),
      InterfaceTheme.LIGHT,
      LARGEST_INTERFACE_SIZE,
    )
  }

  @Test
  fun aQuestionFits() = runComposeUiTest {
    prompt(PromptSpecs(GuiStrings.STRINGS).saveChanges())
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun aQuestionWithDetailsFits() = runComposeUiTest {
    prompt(PromptSpecs(GuiStrings.STRINGS).unexpectedError("It failed.", "java.io.IOException"))
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theSettingsFit() = runComposeUiTest {
    showSettingsDialog(host, GameOptions.defaults(), LARGEST_INTERFACE_SIZE) {}
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun aboutFits() = runComposeUiTest {
    showAboutDialog(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE) { false }
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theSampleCitiesFit() = runComposeUiTest {
    chooseSampleCity(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE)
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theScenariosFit() = runComposeUiTest {
    chooseScenario(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE)
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }
}
