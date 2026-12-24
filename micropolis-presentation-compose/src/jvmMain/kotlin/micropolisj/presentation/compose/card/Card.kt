package micropolisj.presentation.compose.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private val CARD_SHAPE = RoundedCornerShape(12.dp)
private val CARD_SHADOW = 6.dp
private val PICTURE_EDGE = 40.dp

/** A card that floats over the map, [width] wide, whose [content] scrolls where the map is low. */
@Composable
internal fun MapCard(width: Dp, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
  val spacing = MicropolisTheme.spacing
  Surface(
    modifier.width(width),
    shape = CARD_SHAPE,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = CARD_SHADOW,
  ) {
    Column(
      Modifier.verticalScroll(rememberScrollState())
        .padding(start = spacing.m, end = spacing.m, top = spacing.s, bottom = spacing.m),
      verticalArrangement = Arrangement.spacedBy(spacing.s),
      content = content,
    )
  }
}

/** The title of a card beside its [picture], with a button that closes the card. */
@Composable
internal fun CardTitle(title: String, onClose: () -> Unit, picture: @Composable () -> Unit) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    picture()
    Text(title, Modifier.weight(1f), style = MicropolisTheme.type.section)
    val close = guiText("query.close")
    IconButton(
      onClick = clicking(onClose),
      modifier =
        Modifier.size(MicropolisTheme.sizes.control)
          .focusRing(MicropolisTheme.shapes.button)
          .semantics { contentDescription = close },
    ) {
      Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

/** The frame of the small picture in the title of a card. */
@Composable
internal fun Modifier.cardPicture(): Modifier {
  val shape = MicropolisTheme.shapes.button
  return size(PICTURE_EDGE)
    .clip(shape)
    .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant, shape)
}
