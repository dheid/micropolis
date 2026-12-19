package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
internal actual fun FormScrollbar(state: ScrollState, modifier: Modifier, alignment: Alignment) {
  Box(modifier, alignment) {
    // the look of the scroll bar is the theme's (LocalScrollbarStyle)
    VerticalScrollbar(rememberScrollbarAdapter(state), Modifier.fillMaxHeight())
  }
}
