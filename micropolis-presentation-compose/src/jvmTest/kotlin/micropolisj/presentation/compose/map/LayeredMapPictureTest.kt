package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.CityRect
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.chalk.ChalkPoint
import micropolisj.presentation.client.map.CursorArea
import micropolisj.presentation.client.map.ToolCursorColors
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.RouteLine
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.compose.effect.MapPostEffect
import micropolisj.presentation.compose.effect.renderEffectOf
import micropolisj.presentation.compose.effect.smogPicture
import micropolisj.presentation.compose.flow.flowPicture
import micropolisj.presentation.compose.registerGraphics
import micropolisj.presentation.compose.route.RoutePath
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 640
private const val HEIGHT = 448
private const val MILLIS = 700

// the picture turned negative, which shows where the effect layer ends
private val NEGATIVE =
  MapPostEffect(
    """
    uniform shader content;
    half4 main(float2 p) {
      half4 c = content.eval(p);
      return half4(c.a - c.r, c.a - c.g, c.a - c.b, c.a);
    }
    """
  )

/**
 * The large map drawn in layers is, pixel by pixel, the picture drawn on one canvas, and with a
 * post effect the one of the effect canvas with the marks above it, with every effect switched on.
 */
class LayeredMapPictureTest {
  private val city: City =
    builtCity().also {
      it.cityMap.setTile(12, 6, FIRE)
      it.cityMap.setTile(14, 6, RADTILE)
    }
  private val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), CLASSIC_SHEETS))

  private fun scene(night: Boolean): MapScene {
    registerGraphics()
    val layer = layerOf(city)
    val roads = roadCity(130)
    val stroke = MicropolisTool.RESIDENTIAL.beginStroke(city.toolTarget, 8, 8)
    val feedback = BuildFeedback(CityMapState(city.mapSource, TILE, StoppedTimer).view, Random(1))
    feedback.applied(MicropolisTool.POLICE, CityRect(5, 5, 3, 3))
    feedback.advance(100)
    val phase = if (night) DayPhase.NIGHT else DayPhase.DAY
    val cursor =
      ToolMark(
        CursorArea(10, 3, 3, 3),
        ToolCursorColors(0xFF00FF00.toInt(), 0x6000FF00),
        setOf(CityLocation(10, 3)),
        setOf(),
      )
    return sceneOf(
      layer,
      sprites = arrayOf(GlidingSprite(0, 96)),
      tilesByShader = true,
      spriteShadows = SpriteShadow.SOFT,
      smog = smogPicture(city.mapSource.overlays().pollution()),
      smogByShader = true,
      waterShimmer = true,
      floodAnimation = true,
      groundVariation = true,
      softBorders = true,
      swayingTrees = true,
      fireLight = true,
      fireMillis = MILLIS,
      light = LightMix(phase, phase, 0),
      nightLights = true,
      lightLevel = if (night) 1f else 0f,
      waterMirror = true,
      mirrorMillis = MILLIS,
      surf = true,
      bounces = feedback,
      buildingShadows = true,
      shadowLevel = if (night) 0f else 1f,
      radiation = true,
      radiationMillis = MILLIS,
      contactShadows = true,
      previewGlow = true,
      previewMillis = MILLIS,
      waterDepth = true,
      glitterLevel = if (night) 0f else 1f,
      glitterMillis = MILLIS,
      cloudShadows = true,
      cloudMillis = MILLIS,
      darkWindows = true,
      highClouds = true,
      flow = flowPicture(roads.tiles(), roads.overlays().trafficDensity()),
      flowPhase = 0.3f,
      route = RoutePath(RouteLine.through((2..9).map { CityLocation(it, 2) })),
      markColor = Color.Magenta,
      reach = setOf(CityLocation(3, 3), CityLocation(4, 3)),
      roadlessZones = listOf(CityLocation(6, 12)),
      cursor = cursor,
      preview = stroke.preview,
      chalk = listOf(ChalkLine(listOf(ChalkPoint(10, 10), ChalkPoint(200, 90)))),
    )
  }

  private fun pixels(content: @Composable () -> Unit): IntArray {
    val composed = ImageComposeScene(WIDTH, HEIGHT, Density(1f), content = content)
    try {
      return composed.render().toComposeImageBitmap().toPixelMap().buffer
    } finally {
      composed.close()
    }
  }

  private fun layered(scene: MapScene, effects: List<MapPostEffect>): IntArray = pixels {
    MapCanvases(Modifier.fillMaxSize(), effects, pictures, 1f) { scene }
  }

  private fun onOneCanvas(scene: MapScene): IntArray = pixels {
    Canvas(Modifier.fillMaxSize()) { drawMap(scene, pictures, 1f) }
  }

  private fun onTwoCanvases(scene: MapScene): IntArray = pixels {
    Box {
      Canvas(
        Modifier.fillMaxSize().graphicsLayer {
          renderEffect = renderEffectOf(listOf(NEGATIVE), size)
        }
      ) {
        drawMapGround(scene, pictures, 1f)
      }
      Canvas(Modifier.fillMaxSize()) { drawMapMarks(scene, pictures, 1f) }
    }
  }

  @Test
  fun `shows by day what one canvas shows`() {
    val scene = scene(night = false)

    assertThat(layered(scene, emptyList())).isEqualTo(onOneCanvas(scene))
  }

  @Test
  fun `shows by night what one canvas shows`() {
    val scene = scene(night = true)

    assertThat(layered(scene, emptyList())).isEqualTo(onOneCanvas(scene))
  }

  @Test
  fun `shows by day with a post effect what the effect canvas and the marks show`() {
    val scene = scene(night = false)

    assertThat(layered(scene, listOf(NEGATIVE))).isEqualTo(onTwoCanvases(scene))
  }

  @Test
  fun `shows by night with a post effect what the effect canvas and the marks show`() {
    val scene = scene(night = true)

    assertThat(layered(scene, listOf(NEGATIVE))).isEqualTo(onTwoCanvases(scene))
  }
}
