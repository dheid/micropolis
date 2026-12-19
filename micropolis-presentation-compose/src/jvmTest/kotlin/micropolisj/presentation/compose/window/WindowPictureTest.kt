package micropolisj.presentation.compose.window

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletableFuture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class WindowPictureTest {
  private val picture = WindowPicture()

  private fun ComposeUiTest.take(): ImageBitmap {
    setContent {
      Box(Modifier.pictured(picture, Color.Blue).size(20.dp)) {
        Box(Modifier.size(10.dp).background(Color.Red))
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
  fun isTakenOnlyOnce() = runComposeUiTest {
    take()

    assertThat(picture.wanted.value).isNull()
  }
}
