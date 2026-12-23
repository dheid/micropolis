package micropolisj.presentation.compose.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Whether the player wants to see the read hints again, which happens once they save. */
internal class HintsAgain {
  var wanted: Boolean by mutableStateOf(false)
}
