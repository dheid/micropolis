package micropolisj.presentation.compose.rules

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class RulesDialogTest {
  private val host = DialogHost()

  @Test
  fun opensADialogWithTheRules() = runComposeUiTest {
    showRulesDialog(host, InterfaceTheme.LIGHT, 1f, CityRule.entries.toSet()) {}

    assertThat(host.dialogs()).hasSize(1)
  }

  @Test
  fun closesWhenTheDialogIsAnswered() = runComposeUiTest {
    val closed = showRulesDialog(host, InterfaceTheme.LIGHT, 1f, CityRule.entries.toSet()) {}
    host.dialogs().single().closeRequested()

    assertThat(closed.toCompletableFuture().isDone).isTrue()
  }
}
