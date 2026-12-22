package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import kotlinx.coroutines.launch
import micropolisj.presentation.compose.map.LocalGpuRendering

// the frames until the content has drawn itself anew without the GPU
private const val SETTLING_FRAMES = 2

/**
 * A picture of what the game window draws, never of the screen, so that nothing of other programs
 * is in it: the part with [Modifier.pictured] records itself when it is asked for.
 *
 * The picture is computed on the CPU and on the UI thread, where the shaders that the GPU runs take
 * many seconds, so the content in [PlainWhileTaken] draws without them until it is taken.
 */
internal class WindowPicture {
  // state without accessors, which SpotBugs would take for setters of a mutable class
  val wanted = mutableStateOf<CompletableFuture<ImageBitmap?>?>(null)

  /** Completes with the picture once the part has drawn itself for it. */
  fun take(): CompletionStage<ImageBitmap?> {
    val picture = wanted.value ?: CompletableFuture<ImageBitmap?>()
    wanted.value = picture
    return picture
  }
}

/** Draws [content] as without a GPU while the picture is taken. */
@Composable
internal fun WindowPicture.PlainWhileTaken(content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalGpuRendering provides (LocalGpuRendering.current && wanted.value == null),
    content = content,
  )
}

/** The part that [picture] shows, on [background] where it draws nothing itself. */
@Composable
internal fun Modifier.pictured(picture: WindowPicture, background: Color): Modifier {
  val layer = rememberGraphicsLayer()
  val scope = rememberCoroutineScope()
  val settled = remember { mutableStateOf<CompletableFuture<ImageBitmap?>?>(null) }
  val wanted = picture.wanted.value
  LaunchedEffect(wanted) {
    if (wanted != null) {
      repeat(SETTLING_FRAMES) { withFrameNanos {} }
      settled.value = wanted
    }
  }
  return drawWithContent {
    val pending = settled.value
    if (pending == null || pending.isDone) {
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
