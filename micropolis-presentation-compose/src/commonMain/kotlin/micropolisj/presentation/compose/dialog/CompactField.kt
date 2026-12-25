package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * A field of one line for the [text] below its [label], as high as a button, with [beside] in its
 * row. It is drawn in the error color while there is a [problem].
 */
@Composable
internal fun CompactField(
  label: String,
  text: TextFieldState,
  modifier: Modifier = Modifier,
  problem: String = "",
  input: InputTransformation? = null,
  beside: @Composable RowScope.() -> Unit = {},
) {
  val scheme = MaterialTheme.colorScheme
  val interactions = remember { MutableInteractionSource() }
  val focused by interactions.collectIsFocusedAsState()
  LabelAbove(label, spoken = false, beside) {
    BasicTextField(
      text,
      modifier.weight(1f).semantics {
        contentDescription = label
        if (problem.isNotEmpty()) error(problem)
      },
      textStyle = MicropolisTheme.type.body.copy(color = scheme.onSurface),
      inputTransformation = input,
      lineLimits = TextFieldLineLimits.SingleLine,
      interactionSource = interactions,
      cursorBrush = SolidColor(scheme.primary),
      decorator = { inner ->
        val color =
          when {
            problem.isNotEmpty() -> scheme.error
            focused -> scheme.primary
            else -> scheme.outline
          }
        FieldBox(color, strong = focused) { inner() }
      },
    )
  }
}

/** A text to pass on in a box as that of a field, which can be selected but not changed. */
@Composable
internal fun FixedField(
  label: String,
  value: String,
  beside: @Composable RowScope.() -> Unit = {},
) {
  LabelAbove(label, spoken = true, beside) {
    Box(Modifier.weight(1f)) {
      FieldBox(MaterialTheme.colorScheme.outline, strong = false) {
        SelectionContainer { Text(value, style = MicropolisTheme.type.value) }
      }
    }
  }
}

/** [field] and what stands [beside] it in one row, below the [label]. */
@Composable
private fun LabelAbove(
  label: String,
  spoken: Boolean,
  beside: @Composable RowScope.() -> Unit,
  field: @Composable RowScope.() -> Unit,
) {
  Column {
    // a field that can be changed names itself to a screen reader
    Text(
      label,
      if (spoken) Modifier else Modifier.clearAndSetSemantics {},
      style = MicropolisTheme.type.label,
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      field()
      // the button beside it, not its ring, ends at the margin
      Row(Modifier.offset(x = focusRingRoom())) { beside() }
    }
  }
}

@Composable
private fun FieldBox(color: Color, strong: Boolean, content: @Composable () -> Unit) {
  val sizes = MicropolisTheme.sizes
  val shape = MicropolisTheme.shapes.control
  Box(
    Modifier.fillMaxWidth()
      .background(MaterialTheme.colorScheme.surfaceContainerLowest, shape)
      .border(if (strong) sizes.focusRing else sizes.divider, color, shape)
      .heightIn(min = sizes.control)
      .padding(horizontal = MicropolisTheme.spacing.s, vertical = MicropolisTheme.spacing.xs),
    contentAlignment = Alignment.CenterStart,
  ) {
    content()
  }
}
