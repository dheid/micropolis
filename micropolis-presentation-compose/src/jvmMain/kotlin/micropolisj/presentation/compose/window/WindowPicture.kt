package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import kotlinx.coroutines.launch

/**
 * A picture of what the game window draws, never of the screen, so that nothing of other programs
 * is in it: the part with [Modifier.pictured] records itself when it is asked for.
 */
internal class WindowPicture {
  // state without accessors, which SpotBugs would take for setters of a mutable class
  val wanted = mutableStateOf<CompletableFuture<ImageBitmap?>?>(null)

  /** Completes with the picture after the part is drawn next. */
  fun take(): CompletionStage<ImageBitmap?> {
    val picture = wanted.value ?: CompletableFuture<ImageBitmap?>()
    wanted.value = picture
    return picture
  }
}

/** The part that [picture] shows, on [background] where it draws nothing itself. */
@Composable
internal fun Modifier.pictured(picture: WindowPicture, background: Color): Modifier {
  val layer = rememberGraphicsLayer()
  val scope = rememberCoroutineScope()
  return drawWithContent {
    val pending = picture.wanted.value
    if (pending == null) {
      drawContent()
    } else {
      layer.record {
        drawRect(background)
        this@drawWithContent.drawContent()
      }
      drawLayer(layer)
      scope.launch {
        picture.wanted.value = null
        pending.complete(layer.toImageBitmap())
      }
    }
  }
}
