package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * A text that arrives later, which a screen reader then reads out. It is there without a text too,
 * because a screen reader only reads out changes of a region it knows, but takes no room then.
 */
@Composable
internal fun LiveText(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  style: TextStyle = MicropolisTheme.type.body,
) {
  Text(
    text,
    modifier.then(if (text.isEmpty()) Modifier.height(0.dp) else Modifier).semantics {
      liveRegion = LiveRegionMode.Polite
    },
    color,
    style = style,
  )
}
