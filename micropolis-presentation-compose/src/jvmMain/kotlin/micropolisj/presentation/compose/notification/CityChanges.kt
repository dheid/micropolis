package micropolisj.presentation.compose.notification

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.map.AnimatedTiles

/** Counts the changes of a city with [tiles], so that what reads the count is drawn again. */
internal class CityChanges(private val tiles: AnimatedTiles) : MapListener {
  var count: Int by mutableIntStateOf(0)
    private set

  override fun tileChanged(xpos: Int, ypos: Int) {
    tiles.restart(xpos, ypos)
    count++
  }

  override fun tilesAnimated() {
    tiles.showNextFrame()
    count++
  }

  override fun wholeMapChanged() {
    tiles.restartAll()
    count++
  }

  override fun spriteMoved(sprite: SpriteView) {
    count++
  }

  override fun mapOverlayDataChanged() {
    // the excerpt shows no overlay
  }
}
