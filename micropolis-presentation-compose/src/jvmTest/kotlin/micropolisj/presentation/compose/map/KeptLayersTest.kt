package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import java.util.Random
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 640
private const val HEIGHT = 448
private const val RESTED_MILLIS = 200L
private const val SETTLE_MILLIS = 100L

/** The large map keeps the groups that rest as textures, and only with a GPU. */
@OptIn(ExperimentalTestApi::class)
class KeptLayersTest {
  private val city = builtCity()
  private val layer = layerOf(city)
  private val pictures = MapPictures(SpriteImages(), GhostTiles(TileFrames.load(), CLASSIC_SHEETS))
  private val counter = MapDrawCounter()
  private var origin by mutableIntStateOf(0)
  private var now = 0L

  private fun scene() =
    sceneOf(layer, origin = IntOffset(origin, 0), tilesByShader = true, contactShadows = true)

  private fun mapScene(keeps: Boolean) =
    ImageComposeScene(WIDTH, HEIGHT, Density(1f)) {
      CompositionLocalProvider(LocalMapProbe provides counter) {
        MapCanvases(
          Modifier.fillMaxSize(),
          emptyList(),
          pictures,
          1f,
          observe = { layer.tilesVersion },
          keeps = keeps,
          millis = { now },
          scene = ::scene,
        )
      }
    }

  private fun ImageComposeScene.pixels(): IntArray {
    Snapshot.sendApplyNotifications()
    return render().toComposeImageBitmap().toPixelMap().buffer
  }

  // what is shown after a rest and [change], with and without keeping
  private fun shownAfter(keeps: Boolean, change: () -> Unit): IntArray {
    val composed = mapScene(keeps)
    try {
      composed.pixels()
      now += RESTED_MILLIS
      change()
      return composed.pixels()
    } finally {
      composed.close()
    }
  }

  private fun burn() {
    city.cityMap.setTile(3, 3, FIRE)
    layer.tileChanged(3, 3)
  }

  @Test
  fun `keeps the resting tiles and ground alone`() {
    shownAfter(keeps = true) { origin = TILE }

    assertThat(counter.kept).containsExactlyInAnyOrder(MapGroup.TILES, MapGroup.GROUND)
  }

  @Test
  fun `keeps nothing without a GPU`() {
    shownAfter(keeps = false) { origin = TILE }

    assertThat(counter.kept).isEmpty()
  }

  @Test
  fun `shows a scrolled view at once and not the kept one`() {
    val direct = shownAfter(keeps = false) { origin = TILE * 3 }
    origin = 0

    val kept = shownAfter(keeps = true) { origin = TILE * 3 }

    // the translucent shadows round by one when they are drawn apart
    assertThat(largestDifference(kept, direct)).isLessThanOrEqualTo(2)
  }

  @Test
  fun `shows a tile that changed after a rest`() {
    val before = shownAfter(keeps = true) {}

    val after = shownAfter(keeps = true, ::burn)

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun `keeps resting groups of the map of the city with a GPU`() = runComposeUiTest {
    val events = RecordedEvents()
    val state =
      CityMapState(City(Random(1)).mapSource.hearing(events), TILE, StoppedTimer, millis = { now })
    mainClock.autoAdvance = false
    setContent { CompositionLocalProvider(LocalMapProbe provides counter) { SmallMap(state) } }
    mainClock.advanceTimeBy(SETTLE_MILLIS)

    now += RESTED_MILLIS
    events.send { it.tileChanged(1, 1) }
    mainClock.advanceTimeBy(SETTLE_MILLIS)

    assertThat(counter.kept).containsExactlyInAnyOrder(MapGroup.TILES, MapGroup.GROUND)
  }
}
