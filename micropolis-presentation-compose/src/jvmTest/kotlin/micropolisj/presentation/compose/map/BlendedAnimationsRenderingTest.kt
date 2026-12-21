package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import java.util.Random
import kotlin.math.abs
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private const val SMOKE = 884
private const val NEXT_SMOKE = 885
private const val ROAD_WITH_CARS = 93
private const val HOUSE = 300
private const val ROUNDING = 2

/**
 * The tile shader blends the image of a looping tile with the next one of its loop, [blendShare] of
 * it; the pictures are compared on the same machine, by what they have in common.
 */
class BlendedAnimationsRenderingTest {
  private fun layerOf(tile: Int, reducedMotion: Boolean = false): MapLayer {
    val city = City(Random(1))
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, tile.toChar())
      }
    }
    ImageComposeScene(1, 1) {}.close()
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(reducedMotion)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun picture(
    tile: Int,
    switchedOn: Boolean = true,
    share: Float = 0f,
    calm: Boolean = false,
    tileSize: Int = TILE,
    reducedMotion: Boolean = false,
  ): BufferedImage =
    rendered(
      sceneOf(
        layerOf(tile, reducedMotion),
        tileSize = tileSize,
        tilesByShader = true,
        calmZoomOut = calm,
        blendedAnimations = switchedOn,
        blendShare = share,
      ),
      SIZE,
      SIZE,
    )

  private fun plain(tile: Int): BufferedImage = picture(tile, switchedOn = false)

  private fun differences(a: BufferedImage, b: BufferedImage): Int =
    (0 until SIZE).sumOf { y ->
      (0 until SIZE).sumOf { x ->
        a.channels(x, y).zip(b.channels(x, y)).sumOf { (one, other) -> abs(one - other) }
      }
    }

  // how many pixels have a channel outside the range of the two pictures it lies between
  private fun outside(mixed: BufferedImage, a: BufferedImage, b: BufferedImage): Int =
    (0 until SIZE * SIZE).count {
      val x = it % SIZE
      val y = it / SIZE
      mixed.channels(x, y).indices.any { c ->
        val low = minOf(a.channels(x, y)[c], b.channels(x, y)[c]) - ROUNDING
        val high = maxOf(a.channels(x, y)[c], b.channels(x, y)[c]) + ROUNDING
        mixed.channels(x, y)[c] !in low..high
      }
    }

  // how many pixels of the mixed picture differ from both pictures it lies between
  private fun between(mixed: BufferedImage, a: BufferedImage, b: BufferedImage): Int =
    (0 until SIZE * SIZE).count {
      val x = it % SIZE
      val y = it / SIZE
      mixed.channels(x, y) != a.channels(x, y) && mixed.channels(x, y) != b.channels(x, y)
    }

  @Test
  fun `the two images of the smoke differ`() {
    assertThat(differences(plain(SMOKE), plain(NEXT_SMOKE))).isPositive()
  }

  @Test
  fun `draws the image as it is at the start of a step`() {
    assertThat(differences(picture(SMOKE, share = 0f), plain(SMOKE))).isZero()
  }

  @Test
  fun `draws the next image at the end of a step`() {
    assertThat(differences(picture(SMOKE, share = 1f), plain(NEXT_SMOKE)))
      .isLessThan(ROUNDING * SIZE * SIZE)
  }

  @Test
  fun `draws colors between the two images halfway`() {
    val halfway = picture(SMOKE, share = 0.5f)

    assertThat(outside(halfway, plain(SMOKE), plain(NEXT_SMOKE))).isZero()
  }

  @Test
  fun `draws pixels that are neither image halfway`() {
    val halfway = picture(SMOKE, share = 0.5f)

    assertThat(between(halfway, plain(SMOKE), plain(NEXT_SMOKE))).isPositive()
  }

  @Test
  fun `draws the image of a step nearer to it a quarter into the step`() {
    val early = differences(picture(SMOKE, share = 0.25f), plain(SMOKE))
    val late = differences(picture(SMOKE, share = 0.75f), plain(SMOKE))

    assertThat(early).isLessThan(late)
  }

  @Test
  fun `draws the picture as without the switch when it is off`() {
    assertThat(differences(picture(SMOKE, switchedOn = false, share = 0.5f), plain(SMOKE))).isZero()
  }

  @Test
  fun `jumps with reduced motion`() {
    val reduced = picture(SMOKE, share = 0.5f, reducedMotion = true)

    assertThat(differences(reduced, plain(SMOKE))).isZero()
  }

  @Test
  fun `leaves a house as it is`() {
    assertThat(differences(picture(HOUSE, share = 0.5f), plain(HOUSE))).isZero()
  }

  @Test
  fun `leaves a road with cars jumping`() {
    assertThat(differences(picture(ROAD_WITH_CARS, share = 0.5f), plain(ROAD_WITH_CARS))).isZero()
  }

  @Test
  fun `blends through the averaged read of the zoomed-out map as well`() {
    val halfway = picture(SMOKE, share = 0.5f, calm = true, tileSize = 6)

    assertThat(differences(halfway, picture(SMOKE, calm = true, tileSize = 6))).isPositive()
  }
}
