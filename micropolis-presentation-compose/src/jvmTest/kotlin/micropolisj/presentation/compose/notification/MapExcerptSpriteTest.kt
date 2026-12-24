package micropolisj.presentation.compose.notification

import androidx.compose.ui.ImageComposeScene
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.foundation.view.MapEventSource
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

private const val EDGE = 160
private const val SEED = 827L
private const val UNITS = 16
private const val FRAME = 16_000_000L
private val PLACE = CityLocation(30, 24)

private class FakeMapEvents : MapEventSource {
  val listeners = mutableListOf<MapListener>()

  override fun subscribe(listener: MapListener) {
    listeners += listener
  }

  override fun unsubscribe(listener: MapListener) {
    listeners -= listener
  }
}

/** The monster standing on a tile. */
private class MonsterAt(private val place: CityLocation) : SpriteView {
  override fun getKind(): SpriteKind = SpriteKind.GOD

  override fun getX(): Int = place.x * UNITS

  override fun getY(): Int = place.y * UNITS

  override fun getLastX(): Int = x

  override fun getLastY(): Int = y

  override fun getOffx(): Int = 0

  override fun getOffy(): Int = 0

  override fun getWidth(): Int = 3 * UNITS

  override fun getHeight(): Int = 3 * UNITS

  override fun getFrame(): Int = 1

  override fun isVisible(): Boolean = true
}

/** The excerpt of the map shows the sprites and follows the changes of the city. */
class MapExcerptSpriteTest {
  private val events = FakeMapEvents()
  private var sprites = emptyArray<SpriteView>()
  private val shown = City(Random(SEED))
  private val tiles = shown.cityMap
  private val city =
    shown.mapSource.let { MapSource(it.tiles(), it.overlays(), { sprites }, events, it.wind()) }

  private fun <R> inScene(use: (ImageComposeScene) -> R): R {
    val scene =
      ImageComposeScene(width = EDGE, height = EDGE) {
        MapExcerpt(city, PLACE, GraphicsSet.classic())
      }
    return try {
      use(scene)
    } finally {
      scene.close()
    }
  }

  private fun pixels(image: Image): List<Byte> = checkNotNull(image.encodeToData()).bytes.toList()

  private fun appearMonster() {
    sprites = arrayOf(MonsterAt(PLACE))
  }

  @Test
  fun `shows a sprite at the place`() {
    val empty = inScene { pixels(it.render()) }
    appearMonster()

    assertThat(inScene { pixels(it.render()) }).isNotEqualTo(empty)
  }

  @Test
  fun `draws again when a sprite moves`() {
    inScene { scene ->
      val before = pixels(scene.render())
      appearMonster()
      events.listeners.forEach { it.spriteMoved(sprites[0]) }

      assertThat(pixels(scene.render(FRAME))).isNotEqualTo(before)
    }
  }

  @Test
  fun `draws the next image of a loop`() {
    tiles.setTile(PLACE.x, PLACE.y, FOUNTAIN)
    inScene { scene ->
      val before = pixels(scene.render())
      events.listeners.forEach { it.tilesAnimated() }

      assertThat(pixels(scene.render(FRAME))).isNotEqualTo(before)
    }
  }

  @Test
  fun `stops listening when it leaves`() {
    inScene { it.render() }

    assertThat(events.listeners).isEmpty()
  }
}
