package micropolisj.presentation.compose.publish

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

// about five countries; always the same, so that nothing moves while the player types
private val LIST_HEIGHT = 200.dp

private const val CHOSEN = "✓ "

/**
 * A search field above the matching countries. The arrow keys choose the previous or next match, so
 * that the keyboard need not walk through every country; a click chooses one too. [onDone] is
 * called once that is over, by Enter or a click.
 */
@Composable
internal fun CountryPicker(
  countries: List<PublishCountry>,
  matching: (String) -> List<PublishCountry>,
  country: String,
  searchLabel: String,
  noMatch: String,
  onDone: () -> Unit,
  onChoose: (String) -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val matches = remember(query, countries) { matching(query) }
  val list = rememberLazyListState()
  val field = remember { FocusRequester() }
  LaunchedEffect(Unit) { field.requestFocus() }
  val chosen = matches.indexOfFirst { it.code == country }
  LaunchedEffect(chosen, matches) { if (chosen >= 0) list.scrollToItem(chosen) }
  fun step(by: Int) {
    if (matches.isNotEmpty()) {
      onChoose(matches[(chosen + by).coerceIn(0, matches.lastIndex)].code)
    }
  }
  Column {
    OutlinedTextField(
      query,
      { query = it },
      Modifier.fillMaxWidth().focusRequester(field).onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        if (enter && event.type == KeyEventType.KeyUp) onDone()
        val down = event.key == Key.DirectionDown
        val arrow = down || event.key == Key.DirectionUp
        if (arrow && event.type == KeyEventType.KeyDown) step(if (down) 1 else -1)
        arrow || enter
      },
      label = { Text(searchLabel) },
      singleLine = true,
    )
    if (matches.isEmpty()) {
      Text(noMatch, Modifier.height(LIST_HEIGHT), style = MicropolisTheme.type.body)
      return@Column
    }
    LazyColumn(Modifier.fillMaxWidth().height(LIST_HEIGHT), list) {
      items(matches, key = { it.code }) { offered ->
        val selected = offered.code == country
        Text(
          (if (selected) CHOSEN else "") + offered.name,
          Modifier.fillMaxWidth()
            .defaultMinSize(minHeight = MicropolisTheme.sizes.target)
            .background(
              if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
              else MaterialTheme.colorScheme.surface
            )
            // the arrow keys of the search field choose; 250 tab stops would help nobody
            .focusProperties { canFocus = false }
            .selectable(selected) {
              onChoose(offered.code)
              onDone()
            }
            .padding(MicropolisTheme.spacing.s),
          fontWeight = if (selected) FontWeight.Bold else null,
          style = MicropolisTheme.type.body,
        )
      }
    }
  }
}
