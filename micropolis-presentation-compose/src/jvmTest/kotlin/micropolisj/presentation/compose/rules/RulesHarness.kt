package micropolisj.presentation.compose.rules

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme

/** What the rules dialog under test handed on: the rules of the last Save, and the Cancels. */
internal class RulesOutcome {
  var saved: Set<CityRule>? = null
  var cancelled: Int = 0
}

/** Shows the rules dialog with [rules] on, in the language and theme given. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showRules(
  outcome: RulesOutcome = RulesOutcome(),
  rules: Set<CityRule> = CityRule.entries.toSet(),
  locale: Locale = Locale.ENGLISH,
  theme: InterfaceTheme = InterfaceTheme.LIGHT,
) {
  setContent {
    MicropolisTheme(theme) {
      CompositionLocalProvider(LocalGuiLocale provides locale) {
        RulesContent(rules, onSave = { outcome.saved = it }, onCancel = { outcome.cancelled++ })
      }
    }
  }
}
