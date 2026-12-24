package micropolisj.presentation.compose.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The height of a row of the table of a card. */
internal val ROW_HEIGHT: Dp = 28.dp

/** The headings of the two columns beside the names, the [second] of them [secondWidth] wide. */
@Composable
internal fun ColumnHeadings(
  nameWidth: Dp,
  first: String,
  second: String,
  secondWidth: Dp,
  tag: String,
) {
  val color = MaterialTheme.colorScheme.onSurfaceVariant
  val style = MicropolisTheme.type.caption
  Row(Modifier.padding(bottom = MicropolisTheme.spacing.xs).testTag(tag)) {
    Spacer(Modifier.width(nameWidth))
    Text(first, Modifier.weight(1f), color = color, style = style)
    Text(second, Modifier.width(secondWidth), color = color, style = style)
  }
  HorizontalDivider(
    Modifier.padding(bottom = MicropolisTheme.spacing.xs),
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}

/** The name of a row, muted, after its small line [icon]. */
@Composable
internal fun RowName(name: String, icon: String, width: Dp) {
  val spacing = MicropolisTheme.spacing
  val muted = MaterialTheme.colorScheme.onSurfaceVariant
  Row(
    Modifier.width(width).padding(end = spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LineIcon(icon, muted, Modifier.size(MicropolisTheme.sizes.smallIcon))
    Text(name, color = muted, style = MicropolisTheme.type.caption)
  }
}
