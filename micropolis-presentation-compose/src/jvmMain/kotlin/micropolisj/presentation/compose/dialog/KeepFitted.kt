package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay

// how long after the fit the borders are looked at again, in milliseconds
private val RECHECKS = longArrayOf(50, 200, 1000)

/**
 * Calls [fit] for every new [content], and again while the window of a dialog is being shown if
 * [bordersChanged] then: the system may report its title bar only after the fit and without
 * resizing the window, which would leave the window that much too short for its buttons.
 */
@Composable
internal fun KeepFitted(content: Any, bordersChanged: () -> Boolean, fit: () -> Unit) {
  val changed by rememberUpdatedState(bordersChanged)
  val again by rememberUpdatedState(fit)
  LaunchedEffect(content) {
    again()
    for (wait in RECHECKS) {
      delay(wait)
      if (changed()) again()
    }
  }
}
