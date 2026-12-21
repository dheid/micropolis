package micropolisj.presentation.compose.rules

import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/** Shows the rules dialog. */
public fun showRulesDialog(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  rules: Set<CityRule>,
  onSave: Consumer<Set<CityRule>>,
): CompletionStage<Unit> {
  return host.askThemed("rules.title", theme, zoom, Unit) { answer ->
    RulesContent(rules, onSave = { onSave.accept(it) }, onCancel = { answer(Unit) })
  }
}
