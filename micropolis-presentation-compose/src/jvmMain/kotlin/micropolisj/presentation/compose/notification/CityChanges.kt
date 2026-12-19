package micropolisj.presentation.compose.notification

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.SpriteView

/** Counts the changes of a city, so that what reads the count is drawn again. */
internal class CityChanges : MapListener {
  var count: Int by mutableIntStateOf(0)
    private set

  override fun tileChanged(xpos: Int, ypos: Int) {
    count++
  }

  override fun wholeMapChanged() {
    count++
  }

  override fun spriteMoved(sprite: SpriteView) {
    count++
  }

  override fun mapOverlayDataChanged() {
    // the excerpt shows no overlay
  }
}
