package micropolisj.presentation.compose.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * What the player typed into the filter of the effects. The dialog holds it, so that Escape, which
 * the dialog sees before the field does, can clear it before it closes the dialog.
 */
internal class EffectQuery {
  var text: String by mutableStateOf("")

  /** Whether there is text to clear. */
  fun isNotEmpty(): Boolean = text.isNotEmpty()
}
