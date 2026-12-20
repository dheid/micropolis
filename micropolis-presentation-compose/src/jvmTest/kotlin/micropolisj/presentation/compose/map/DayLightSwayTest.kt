package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private const val COLOR_MASK = 0xff
private const val GREEN_SHIFT = 8
private val EVENING = LightMix(DayPhase.DAY, DayPhase.DUSK, 600)

/** Every read of the atlas by the tile shader is lit, the swaying woods too. */
class DayLightSwayTest {
  private val city = builtCity()

  private fun layer(): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, WOODS.code.toChar())
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(false)
    return MapLayer(
      city.mapSource,
      motion,
      TileFrames.load(),
      TileSheets(),
      TileTints.none(),
    )
  }

  private fun greenness(sway: Boolean, light: LightMix?): Int {
    val scene =
      sceneOf(layer(), IntOffset.Zero, tilesByShader = true, swayingTrees = sway, light = light)
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE).sumOf {
      it shr GREEN_SHIFT and COLOR_MASK
    }
  }

  @Test
  fun `a still wood is less green in the evening`() {
    assertThat(greenness(sway = false, light = EVENING))
      .isLessThan(greenness(sway = false, light = null))
  }

  @Test
  fun `a swaying wood is less green in the evening`() {
    assertThat(greenness(sway = true, light = EVENING))
      .isLessThan(greenness(sway = true, light = null))
  }
}
