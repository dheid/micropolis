package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ROW_SHAPE = RoundedCornerShape(6.dp)
private val THUMBNAIL_WIDTH = 40.dp
private val THUMBNAIL_HEIGHT = 34.dp

// the tint of the selected city, light enough that its text keeps 4.5 : 1
private const val SELECTED_TINT = 0.12f

/**
 * A recently played city as the "new city" dialog lists it: its [name], when it was [saved] and the
 * date of the city ([cityDate]).
 */
public data class RecentCityRow(val name: String, val saved: String, val cityDate: String)

/**
 * The [recent] cities, [selected] one marked by the accent: a click selects, a double click, Enter
 * and the primary button continue, the arrow keys move the selection.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RecentCities(
  recent: List<RecentCityRow>,
  selected: Int,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit,
) {
  val requesters = remember(recent.size) { List(recent.size) { FocusRequester() } }
  var movedByKey by remember { mutableStateOf(false) }
  // the focus follows the selection once the arrow keys moved it
  LaunchedEffect(selected) {
    if (movedByKey) requesters.getOrNull(selected)?.requestFocus()
    movedByKey = false
  }
  Column(
    Modifier.selectableGroup().onPreviewKeyEvent { event ->
      val step =
        when (event.key) {
          Key.DirectionUp -> -1
          Key.DirectionDown -> 1
          else -> 0
        }
      if (step != 0 && event.type == KeyEventType.KeyDown) {
        val next = (selected + step).coerceIn(recent.indices)
        if (next != selected) {
          movedByKey = true
          handlers.onSelectRecent(next)
        }
      }
      step != 0
    },
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    recent.forEachIndexed { index, city ->
      RecentCity(
        city,
        index == selected,
        Modifier.focusRequester(requesters[index]),
        onSelect = { handlers.onSelectRecent(index) },
        onContinue = handlers.onContinue,
      ) {
        thumbnail(index)
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentCity(
  city: RecentCityRow,
  selected: Boolean,
  modifier: Modifier,
  onSelect: () -> Unit,
  onContinue: () -> Unit,
  thumbnail: @Composable () -> Unit,
) {
  SelectableRow(selected, modifier, onSelect, onContinue) {
    Box(
      Modifier.size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
        .clip(ROW_SHAPE)
        .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
      thumbnail()
    }
    // the date of the city beside the name, so that the time of saving keeps a line of its own
    Column(Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          city.name,
          Modifier.weight(1f),
          style = MicropolisTheme.type.label,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(city.cityDate, style = MicropolisTheme.type.caption, maxLines = 1)
      }
      Text(
        city.saved,
        style = MicropolisTheme.type.caption,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * The new map as the first entry of the list, named [title] and described by [hint]: a click
 * selects it, a double click and Enter found the city.
 */
@Composable
internal fun NewMapRow(
  title: String,
  hint: String,
  selected: Boolean,
  onSelect: () -> Unit,
  onFound: () -> Unit,
) {
  SignRow("+", title, hint, selected, onSelect, onFound)
}

/**
 * The tutorial as an entry of the list, named [title] and described by [hint]: a click selects it,
 * a double click and Enter start it.
 */
@Composable
internal fun TutorialRow(
  title: String,
  hint: String,
  selected: Boolean,
  onSelect: () -> Unit,
  onStart: () -> Unit,
) {
  SignRow("?", title, hint, selected, onSelect, onStart)
}

/** An entry that has a [sign] instead of a picture. */
@Composable
private fun SignRow(
  sign: String,
  title: String,
  hint: String,
  selected: Boolean,
  onSelect: () -> Unit,
  onActivate: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  SelectableRow(selected, Modifier, onSelect, onActivate) {
    Box(
      Modifier.size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
        .border(MicropolisTheme.sizes.divider, scheme.outline, ROW_SHAPE),
      contentAlignment = Alignment.Center,
    ) {
      Text(sign, color = scheme.onSurfaceVariant)
    }
    Column(Modifier.weight(1f)) {
      Text(title, style = MicropolisTheme.type.label, fontWeight = FontWeight.SemiBold)
      Text(hint, style = MicropolisTheme.type.caption)
    }
  }
}

/**
 * An entry of the list, marked by the accent while [selected]: a click calls [onSelect], a double
 * click and Enter [onActivate].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SelectableRow(
  selected: Boolean,
  modifier: Modifier,
  onSelect: () -> Unit,
  onActivate: () -> Unit,
  content: @Composable RowScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier
      .fillMaxWidth()
      .focusRing()
      .background(
        if (selected) scheme.primary.copy(alpha = SELECTED_TINT) else Color.Transparent,
        ROW_SHAPE,
      )
      .border(
        MicropolisTheme.sizes.divider,
        if (selected) scheme.primary else Color.Transparent,
        ROW_SHAPE,
      )
      .onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        if (enter && event.type == KeyEventType.KeyUp) onActivate()
        enter
      }
      .semantics { this.selected = selected }
      .combinedClickable(role = Role.Button, onDoubleClick = onActivate, onClick = onSelect)
      .padding(horizontal = MicropolisTheme.spacing.s, vertical = MicropolisTheme.spacing.s),
    horizontalArrangement =
      Arrangement.spacedBy(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
    content = content,
  )
}
