package micropolisj.presentation.compose.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

private val BAR_HEIGHT = 4.dp
private const val STILL_SHARE = 0.4f

/**
 * That the forecast is running, without telling how far it is; with [reducedMotion] a bar that
 * stands still, which a screen reader hears as the same kind of progress.
 */
@Composable
internal fun Progress(reducedMotion: Boolean) {
  val whole = Modifier.fillMaxWidth().height(BAR_HEIGHT)
  if (reducedMotion) {
    val scheme = MaterialTheme.colorScheme
    Box(whole.background(scheme.outlineVariant).progressSemantics().testTag("preview.still")) {
      Box(Modifier.fillMaxWidth(STILL_SHARE).height(BAR_HEIGHT).background(scheme.primary))
    }
  } else {
    LinearProgressIndicator(whole.testTag("preview.moving"))
  }
}
