package micropolisj.presentation.compose.map

import micropolisj.foundation.map.TileConstants.RIVER
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400

/** The shader reads the atlas and the chunks copy from it, so both must show the same tint. */
class TileTintRenderingTest {
  private val city = builtCity().also { it.cityMap.setTile(5, 5, RIVER) }
  private val layer = layerOf(city, riverTint)

  private fun pixels(byShader: Boolean): IntArray {
    val scene = sceneOf(layer, sprites = emptyArray(), tilesByShader = byShader)
    return rendered(scene, VIEW, VIEW).getRGB(0, 0, VIEW, VIEW, null, 0, VIEW)
  }

  @Test
  fun `pixelated shader and chunks draw the same tint`() {
    assertThat(pixels(true)).isEqualTo(pixels(false))
  }
}
