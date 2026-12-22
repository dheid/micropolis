package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import java.awt.image.BufferedImage
import kotlin.math.abs
import kotlin.math.min
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.compose.map.CLASSIC_SHEETS
import micropolisj.presentation.compose.map.GhostTiles
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.MapPictures
import micropolisj.presentation.compose.map.MapScene
import micropolisj.presentation.compose.map.SpriteImages
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.drawGroup
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Surface
import org.junit.jupiter.api.Test

private const val VIEW = 200
private const val COLUMN = 4
private const val ROAD_ROW = 6

// each single pass rounds to 8 bits on its own
private const val TOLERANCE = 4
private const val OPAQUE = 0xff

private val SHIFTS = listOf(24, 16, 8, 0)

/** Counts the rectangles drawn into [canvas], which each pass of a light is one of. */
private class CountingCanvas(private val canvas: Canvas) : Canvas by canvas {
  var rectangles: Int = 0
    private set

  override fun drawRect(left: Float, top: Float, right: Float, bottom: Float, paint: Paint) {
    rectangles++
    canvas.drawRect(left, top, right, bottom, paint)
  }
}

/** The added lights of the map, which one pass draws all at once. */
class MapLightsRenderingTest {
  private val city = builtCity()

  /** A road at night between water, with a fire and a radioactive tile beside it. */
  private fun built(): MapLayer {
    city.cityMap.setTile(COLUMN, ROAD_ROW, ROADS)
    city.cityMap.setTile(COLUMN + 1, ROAD_ROW, ROADS)
    city.cityMap.setTile(COLUMN, ROAD_ROW - 1, RIVER)
    city.cityMap.setTile(COLUMN, ROAD_ROW + 1, RIVER)
    city.cityMap.setTile(COLUMN + 1, ROAD_ROW + 1, FIRE)
    city.cityMap.setTile(COLUMN + 1, ROAD_ROW - 1, RADTILE)
    return layerOf(city)
  }

  private fun scene(
    layer: MapLayer,
    fire: Boolean = false,
    radiation: Boolean = false,
    lamps: Boolean = false,
    mirror: Boolean = false,
  ): MapScene =
    sceneOf(
      layer,
      sprites = emptyArray(),
      fireLight = fire,
      radiation = radiation,
      nightLights = lamps,
      lightLevel = 1f,
      waterMirror = mirror,
    )

  private fun lightPasses(scene: MapScene): Int {
    val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), CLASSIC_SHEETS))
    return Surface.makeRasterN32Premul(VIEW, VIEW).use { surface ->
      val canvas = CountingCanvas(surface.canvas.asComposeCanvas())
      CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        canvas,
        Size(VIEW.toFloat(), VIEW.toFloat()),
      ) {
        drawGroup(MapGroup.LIGHTS, scene, pictures, 1f)
      }
      canvas.rectangles
    }
  }

  private fun channel(image: BufferedImage, x: Int, y: Int, shift: Int): Int =
    image.getRGB(x, y) ushr shift and OPAQUE

  /** How far [all] is from [none] plus what each of [singles] adds to it, in the worst channel. */
  private fun largestDifference(
    all: BufferedImage,
    none: BufferedImage,
    singles: List<BufferedImage>,
  ): Int =
    (0 until VIEW).maxOf { y ->
      (0 until VIEW).maxOf { x ->
        SHIFTS.maxOf { shift ->
          val base = channel(none, x, y, shift)
          val added = singles.sumOf { channel(it, x, y, shift) - base }
          abs(channel(all, x, y, shift) - min(OPAQUE, base + added))
        }
      }
    }

  @Test
  fun `adds all lights in one pass`() {
    val all = scene(built(), fire = true, radiation = true, lamps = true, mirror = true)

    assertThat(lightPasses(all)).isEqualTo(1)
  }

  @Test
  fun `draws no pass without a light`() {
    assertThat(lightPasses(scene(built()))).isZero()
  }

  @Test
  fun `shows the lights together as the sum of each one`() {
    val layer = built()
    fun view(scene: MapScene): BufferedImage = rendered(scene, VIEW, VIEW)
    val lamps = view(scene(layer, lamps = true))
    val none = view(scene(layer))
    // the reflection needs the lamps, so what it adds is what it adds to them
    val mirrored = view(scene(layer, lamps = true, mirror = true))
    val mirror =
      BufferedImage(VIEW, VIEW, BufferedImage.TYPE_INT_ARGB).also { picture ->
        for (y in 0 until VIEW) {
          for (x in 0 until VIEW) {
            val argb =
              SHIFTS.fold(0) { sum, shift ->
                val added = channel(mirrored, x, y, shift) - channel(lamps, x, y, shift)
                sum or ((channel(none, x, y, shift) + added).coerceIn(0, OPAQUE) shl shift)
              }
            picture.setRGB(x, y, argb)
          }
        }
      }
    val singles =
      listOf(view(scene(layer, fire = true)), view(scene(layer, radiation = true)), lamps, mirror)
    val all = view(scene(layer, fire = true, radiation = true, lamps = true, mirror = true))

    assertThat(largestDifference(all, none, singles)).isLessThanOrEqualTo(TOLERANCE)
  }
}
