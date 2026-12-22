package micropolisj.presentation.compose.window

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletableFuture
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class WindowPictureTest {
  private val picture = WindowPicture()
  private var gpuSeen = false

  private fun ComposeUiTest.take(): ImageBitmap {
    setContent {
      CompositionLocalProvider(LocalGpuRendering provides true) {
        picture.PlainWhileTaken {
          gpuSeen = LocalGpuRendering.current
          val color = if (LocalGpuRendering.current) Color.Green else Color.Red
          Box(Modifier.pictured(picture, Color.Blue).size(20.dp)) {
            Box(Modifier.size(10.dp).background(color))
          }
        }
      }
    }
    val taken: CompletableFuture<ImageBitmap?> = runOnIdle { picture.take().toCompletableFuture() }
    waitUntil { taken.isDone }
    return checkNotNull(taken.join())
  }

  @Test
  fun showsWhatThePartDraws() = runComposeUiTest {
    val pixels = take().toPixelMap()

    assertThat(listOf(pixels[0, 0], pixels[pixels.width - 1, pixels.height - 1]))
      .containsExactly(Color.Red, Color.Blue)
  }

  @Test
  fun showsThePartAsDrawnWithoutTheGpu() = runComposeUiTest {
    val pixels = take().toPixelMap()

    assertThat(pixels[0, 0]).isEqualTo(Color.Red)
  }

  @Test
  fun drawsWithTheGpuAgainAfterwards() = runComposeUiTest {
    take()
    waitForIdle()

    assertThat(gpuSeen).isTrue()
  }

  @Test
  fun isTakenOnlyOnce() = runComposeUiTest {
    take()

    assertThat(picture.wanted.value).isNull()
  }
}
