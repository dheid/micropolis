package micropolisj.presentation.compose.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// the height of a field with a label, which is what Material gives a field of one line, so that
// the typed text, the placeholder and the clear button cannot make the field taller or shorter
private val UNLABELLED_HEIGHT = 56.dp

/**
 * The field in which the player types what to look for, with a button that clears it. [label]
 * floats above the text; without one the field is named by its [placeholder] for a screen reader,
 * and it keeps its height whatever it holds. Escape clears the text, too, where the dialog sees it,
 * and only closes the dialog when the field is empty.
 */
@Composable
internal fun FilterField(
  query: String,
  placeholder: String,
  clear: String,
  label: String?,
  onChange: (String) -> Unit,
) {
  OutlinedTextField(
    query,
    onChange,
    Modifier.fillMaxWidth()
      .then(if (label == null) Modifier.height(UNLABELLED_HEIGHT) else Modifier)
      .semantics { if (label == null) contentDescription = placeholder },
    label = label?.let { { Text(it) } },
    placeholder = { Text(placeholder) },
    trailingIcon =
      if (query.isEmpty()) null
      else {
        {
          Box(
            Modifier.size(MicropolisTheme.sizes.target)
              .focusRing(MicropolisTheme.shapes.control)
              .clickable(
                role = Role.Button,
                onClickLabel = clear,
                onClick = clicking { onChange("") },
              )
              .semantics { contentDescription = clear },
            contentAlignment = Alignment.Center,
          ) {
            // a cross, which shows that the text goes away, without an icon library
            Text("✕", style = MicropolisTheme.type.label)
          }
        }
      },
    singleLine = true,
  )
}
