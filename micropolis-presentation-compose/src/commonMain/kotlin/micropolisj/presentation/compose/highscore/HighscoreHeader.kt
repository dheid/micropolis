package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import micropolisj.presentation.compose.dialog.FoldButton
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The first row of the window: the switch of the [views], if there is one, and the link that
 * unfolds the [rules] below the row, one sentence on each line.
 */
@Composable
public fun HighscoreHeader(rules: HighscoreRulesState, views: @Composable () -> Unit) {
  var shown by remember { mutableStateOf(false) }
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    FlowRow(
      Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      views()
      FoldButton(rules.link, rules.expanded, rules.collapsed, shown) { shown = !shown }
    }
    if (shown) {
      Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
        rules.sentences.forEach { Text(it, style = MicropolisTheme.type.body) }
      }
    }
  }
}
