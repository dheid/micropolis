package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Android shows where a form goes on while the finger scrolls it, so it has no scroll bar
@Composable
internal actual fun FormScrollbar(state: ScrollState, modifier: Modifier, alignment: Alignment) {}
