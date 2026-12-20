package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import java.util.Random
import micropolisj.foundation.map.CityRect
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.motion.BuildBounce
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 6
private const val SIZE = TILES * TILE

/**
 * The tiles of a new building are drawn once more, scaled, over the map for the time of a bounce.
 */
class BounceRenderingTest {
  private val city = builtCity()
  private val view = MapView(TILES, TILES, TILE)

  private fun layer(): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, if (x in 2..3 && y in 2..3) ROADS else 0.toChar())
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  /** The map with a bounce [millis] old around the four tiles of the road, or none. */
  private fun pixels(millis: Int?, byShader: Boolean): IntArray {
    val feedback = BuildFeedback(view, Random(1))
    if (millis != null) {
      feedback.applied(MicropolisTool.POLICE, CityRect(2, 2, 2, 2))
      feedback.advance(millis)
    }
    val scene = sceneOf(layer(), IntOffset.Zero, tilesByShader = byShader, bounces = feedback)
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
  }

  @Test
  fun `draws the tiles smaller at the start of the bounce`() {
    assertThat(pixels(0, byShader = false)).isNotEqualTo(pixels(null, byShader = false))
  }

  @Test
  fun `draws the tiles larger at the peak of the bounce`() {
    assertThat(pixels(BuildBounce.BOUNCE_MILLIS / 2, byShader = false))
      .isNotEqualTo(pixels(null, byShader = false))
  }

  @Test
  fun `draws the tiles as they are once the bounce is over`() {
    assertThat(pixels(BuildBounce.BOUNCE_MILLIS, byShader = false))
      .isEqualTo(pixels(null, byShader = false))
  }

  @Test
  fun `bounces the tiles drawn by the shader too`() {
    assertThat(pixels(0, byShader = true)).isNotEqualTo(pixels(null, byShader = true))
  }

  @Test
  fun `leaves the tiles away from the area as they are`() {
    assertThat(pixels(0, byShader = false)[0]).isEqualTo(pixels(null, byShader = false)[0])
  }
}
