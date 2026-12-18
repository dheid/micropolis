package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable

/** What fills the places of the main window. */
internal class WindowSlots(
  val menuBar: @Composable () -> Unit,
  val demand: @Composable () -> Unit,
  val status: @Composable () -> Unit,
  val tools: @Composable () -> Unit,
  val map: @Composable () -> Unit,
  val graphs: @Composable () -> Unit,
  val side: @Composable () -> Unit,
)
