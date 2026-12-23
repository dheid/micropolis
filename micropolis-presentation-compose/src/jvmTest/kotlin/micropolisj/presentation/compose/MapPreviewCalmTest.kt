package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 20
private const val PREVIEW = 3 * SIZE
private const val THUMBNAIL = 10

/** How far the green inside a forest may vary, of 1: the tile itself goes from black to green. */
private const val CALM = 0.25f

/** A map of forest only. */
private object Forest : TileView {
  override fun getWidth(): Int = SIZE

  override fun getHeight(): Int = SIZE

  override fun getTile(xpos: Int, ypos: Int): Char = TileConstants.WOODS

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = true

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until SIZE && ypos in 0 until SIZE
}

class MapPreviewCalmTest {
  private fun rangeOfGreen(size: Int, content: @Composable () -> Unit): Float {
    val scene = ImageComposeScene(width = size, height = size, content = content)
    val pixels = scene.render().toComposeImageBitmap().toPixelMap()
    scene.close()
    val greens = (0 until size * size).map { pixels[it % size, it / size].green }
    return greens.max() - greens.min()
  }

  @Test
  fun previewShowsAForestAsACalmArea() {
    val range = rangeOfGreen(PREVIEW) { MapPreview(Forest, GraphicsSet.classic()) }

    assertThat(range).isLessThan(CALM)
  }

  @Test
  fun thumbnailShowsAForestAsACalmArea() {
    val range =
      rangeOfGreen(THUMBNAIL) {
        Box(Modifier.size(THUMBNAIL.dp)) { MapThumbnail(Forest, GraphicsSet.classic()) }
      }

    assertThat(range).isLessThan(CALM)
  }
}
