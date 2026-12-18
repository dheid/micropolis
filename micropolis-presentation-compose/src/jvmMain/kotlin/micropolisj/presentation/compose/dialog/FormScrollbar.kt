package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import micropolisj.presentation.compose.map.mapScrollbarStyle

@Composable
internal actual fun FormScrollbar(state: ScrollState, modifier: Modifier, alignment: Alignment) {
  Box(modifier, alignment) {
    VerticalScrollbar(
      rememberScrollbarAdapter(state),
      Modifier.fillMaxHeight(),
      style = mapScrollbarStyle(MaterialTheme.colorScheme),
    )
  }
}
