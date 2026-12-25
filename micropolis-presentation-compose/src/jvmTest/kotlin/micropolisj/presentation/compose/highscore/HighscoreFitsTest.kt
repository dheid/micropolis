package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.LARGEST_INTERFACE_SIZE
import micropolisj.presentation.compose.dialog.showOnASmallScreen
import micropolisj.presentation.compose.dialog.showsThePrimaryButton
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The window at the largest interface size on a small screen. */
@OptIn(ExperimentalTestApi::class)
class HighscoreFitsTest {
  @Test
  fun keepsItsButtonInView() = runComposeUiTest {
    val host = DialogHost()
    val model = highscores(*manyResults())
    showHighscores(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, model, KEEPS)

    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }
}
