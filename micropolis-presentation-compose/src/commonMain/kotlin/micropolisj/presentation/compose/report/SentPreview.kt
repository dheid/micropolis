package micropolisj.presentation.compose.report

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

private val PREVIEW_HEIGHT = 100.dp
private val PREVIEW_SHAPE = RoundedCornerShape(6.dp)

/** A text the player can read, scroll and copy, such as what is sent. */
@Composable
internal fun SentPreview(text: String) {
  SelectionContainer(
    Modifier.fillMaxWidth()
      .heightIn(max = PREVIEW_HEIGHT)
      .background(MaterialTheme.colorScheme.surfaceContainerLowest, PREVIEW_SHAPE)
      .border(
        MicropolisTheme.sizes.divider,
        MaterialTheme.colorScheme.outlineVariant,
        PREVIEW_SHAPE,
      )
  ) {
    Text(
      text,
      Modifier.verticalScroll(rememberScrollState()).padding(MicropolisTheme.spacing.s),
      style = MicropolisTheme.type.caption,
    )
  }
}
