package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import java.util.Random
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.effect.LayerRest
import micropolisj.presentation.compose.map.layers.KeptPicture
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 640
private const val HEIGHT = 448
private const val RESTED_MILLIS = 200L

/** A group of the map kept as textures shows what drawing it directly shows. */
class KeptPictureTest {
  private val layer = layerOf(builtCity())
  private val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), CLASSIC_SHEETS))

  private fun pixels(
    width: Int = WIDTH,
    height: Int = HEIGHT,
    draw: DrawScope.() -> Unit,
  ): IntArray {
    val composed =
      ImageComposeScene(width, height, Density(1f)) { Canvas(Modifier.fillMaxSize()) { draw() } }
    try {
      return composed.render().toComposeImageBitmap().toPixelMap().buffer
    } finally {
      composed.close()
    }
  }

  private fun DrawScope.drawKept(passes: DrawScope.() -> Unit) {
    KeptPicture(LayerRest().apply { record(0) }).draw(this, RESTED_MILLIS, passes)
  }

  private fun DrawScope.drawPasses(group: MapGroup) {
    val scene =
      sceneOf(
        layer,
        tilesByShader = true,
        groundVariation = true,
        waterDepth = true,
        buildingShadows = true,
        contactShadows = true,
        shadowLevel = 1f,
      )
    drawGroup(group, scene, pictures, 1f)
  }

  // small rectangles of many colors, at places that no texture ends on
  private fun DrawScope.drawPattern() {
    val random = Random(1)
    // opaque below, as the tiles are below the other passes of the map
    drawRect(Color.Gray)
    repeat(4_000) {
      drawRect(
        Color(random.nextInt() or 0xFF000000.toInt()),
        Offset(random.nextInt(size.width.toInt()).toFloat(), random.nextInt(2_200).toFloat()),
        Size(1f + random.nextInt(60), 1f + random.nextInt(60)),
      )
    }
  }

  @Test
  fun `shows the kept tiles as drawn directly`() {
    val direct = pixels { drawPasses(MapGroup.TILES) }

    val kept = pixels { drawKept { drawPasses(MapGroup.TILES) } }

    assertThat(kept).isEqualTo(direct)
  }

  @Test
  fun `shows the kept ground over the tiles within a rounding`() {
    val direct = pixels {
      drawPasses(MapGroup.TILES)
      drawPasses(MapGroup.GROUND)
    }

    val kept = pixels {
      drawPasses(MapGroup.TILES)
      drawKept { drawPasses(MapGroup.GROUND) }
    }

    assertThat(largestDifference(kept, direct)).isLessThanOrEqualTo(2)
  }

  @Test
  fun `shows a canvas wider than one texture as drawn directly`() {
    val direct = pixels(width = 1500) { drawPattern() }

    val kept = pixels(width = 1500) { drawKept { drawPattern() } }

    assertThat(kept).isEqualTo(direct)
  }

  @Test
  fun `shows a canvas larger than a shader tile may be as drawn directly`() {
    val direct = pixels(2600, 2200) { drawPattern() }

    val kept = pixels(2600, 2200) { drawKept { drawPattern() } }

    assertThat(kept).isEqualTo(direct)
  }

  @Test
  fun `records with the matrix of the canvas`() {
    val matrices = mutableListOf<List<Float>>()
    val passes: DrawScope.() -> Unit = {
      matrices.add(drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat.toList())
    }

    pixels {
      drawIntoCanvas { it.translate(8f, 4f) }
      scale(2f, pivot = Offset.Zero) {
        passes()
        drawKept(passes)
      }
    }

    assertThat(matrices.last()).isEqualTo(matrices.first())
  }

  @Test
  fun `shows the kept drawing of a scaled canvas as drawn directly`() {
    val direct = pixels { scale(1.5f, pivot = Offset.Zero) { drawPattern() } }

    val kept = pixels { scale(1.5f, pivot = Offset.Zero) { drawKept { drawPattern() } } }

    // the soft edges of the scaled rectangles are rounded once more
    assertThat(largestDifference(kept, direct)).isLessThanOrEqualTo(2)
  }
}
