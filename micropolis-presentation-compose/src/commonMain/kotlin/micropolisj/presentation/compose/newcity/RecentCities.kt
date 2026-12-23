package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
  SelectableList(recent.size, selected, handlers.onSelectRecent) { index, modifier ->
    val city = recent[index]
    RecentCity(
      city,
      index == selected,
      modifier,
      onSelect = { handlers.onSelectRecent(index) },
      onContinue = handlers.onContinue,
    ) {
      thumbnail(index)
    }
  }
}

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
