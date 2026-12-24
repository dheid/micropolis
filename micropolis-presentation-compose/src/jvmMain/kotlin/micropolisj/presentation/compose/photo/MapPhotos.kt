package micropolisj.presentation.compose.photo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.photo.PhotoArea
import micropolisj.presentation.client.photo.PhotoFrame
import micropolisj.presentation.client.photo.PhotoSource
import micropolisj.presentation.compose.effect.smogPicture
import micropolisj.presentation.compose.light.shift
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.MapCanvases
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.ToolSnapshot
import micropolisj.presentation.compose.map.ViewSnapshot
import micropolisj.presentation.compose.map.sceneOf
import micropolisj.presentation.compose.picture.renderPng

/** A sprite stands where the simulation put it, not between two steps. */
private const val FULL_GLIDE = 1000

/**
 * The pictures of the map of [state], drawn off screen with the effects that are switched on, as
 * the window draws them but with a GPU's effects always, because one picture is worth the time. The
 * animated effects show their state [moment] milliseconds after their start. No cursor and no tool
 * preview are drawn, and the chalk only when the frame asks for it. The haze and the clouds high up
 * (`Altitude`) belong to a view zoomed far out, and a picture is never smaller than 16 pixels a
 * tile, so they never show in it (`MapPhotosTest`).
 */
internal class MapPhotos(
  private val state: CityMapState,
  private val moment: () -> Int = { 0 },
) : PhotoSource {

  override fun wholeMap(): PhotoArea {
    val tiles = state.city.tiles()
    return PhotoArea(0, 0, tiles.width, tiles.height)
  }

  override fun visibleTiles(): PhotoArea {
    val view = ViewSnapshot.of(state.view)
    val first = view.originX.coerceAtLeast(0) / view.tileSize
    val firstRow = view.originY.coerceAtLeast(0) / view.tileSize
    val end =
      ((view.originX + view.width + view.tileSize - 1) / view.tileSize).coerceAtMost(view.columns)
    val endRow =
      ((view.originY + view.height + view.tileSize - 1) / view.tileSize).coerceAtMost(view.rows)
    return PhotoArea(first, firstRow, end - first, endRow - firstRow)
  }

  override fun bandHeight(caption: String, frame: PhotoFrame): Int =
    captionLayout(caption, frame.pixelWidth(), frame.scale.factor).height

  override fun picture(frame: PhotoFrame): ByteArray {
    val tile = frame.scale.factor * PhotoFrame.TILE_PIXELS
    val city = state.city
    // its own layer: the one of the window follows the city and must stay as it is
    val layer = MapLayer(city, state.motion, TileFrames.load(), state.sheets, state.tint)
    try {
      layer.showTowers(state.turningRotors && !state.isMotionReduced)
      val tiles = city.tiles()
      val view =
        mutableStateOf(
          ViewSnapshot(
            frame.area.x * tile,
            frame.area.y * tile,
            tile,
            frame.pixelWidth(),
            frame.mapHeight(),
            tiles.width,
            tiles.height,
          )
        )
      val tools = mutableStateOf(ToolSnapshot(null, null))
      val chalk = mutableStateOf(if (frame.withChalk) state.chalk.lines() else emptyList())
      val smog = if (state.smog) smogPicture(city.overlays().pollution()) else null
      val millis = moment()
      val scene =
        sceneOf(
          state = state,
          layer = layer,
          view = view,
          tools = tools,
          chalk = chalk,
          gpu = true,
          smog = smog,
          glidePermille = { FULL_GLIDE },
          cars = null,
          fireMillis = { millis },
          mirrorMillis = { millis },
          radiationMillis = { millis },
          previewMillis = { millis },
          glitterMillis = { millis },
          cloudShift = { state.clouds.shift },
          rotorMillis = { millis },
        )
      val caption =
        frame.band
          .takeIf { it.height > 0 }
          ?.let { captionLayout(it.text, frame.pixelWidth(), frame.scale.factor) }
      // the haze lies over the places of the window, not of this picture
      val effects = state.postEffects.filterNot { it === state.heatHazeEffect.effect }
      val map: @Composable (Modifier) -> Unit = { modifier ->
        CompositionLocalProvider(LocalGpuRendering provides true) {
          MapCanvases(modifier, effects, state.pictures, 1f) { scene }
        }
      }
      return renderPng(frame.pixelWidth(), frame.pixelHeight()) {
        if (caption == null) {
          map(Modifier.fillMaxSize())
        } else {
          // the scene has one pixel per dp
          Column {
            map(Modifier.fillMaxWidth().height(frame.mapHeight().dp))
            CaptionBand(caption, Modifier.fillMaxWidth().height(frame.band.height.dp))
          }
        }
      }
    } finally {
      layer.release()
    }
  }
}
