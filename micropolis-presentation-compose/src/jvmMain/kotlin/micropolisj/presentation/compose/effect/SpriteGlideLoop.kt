package micropolisj.presentation.compose.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.drop
import micropolisj.presentation.client.maplook.GlideClock

private const val AT_THE_NEW_POSITION = 1000

/**
 * How far the sprites of [map] have glided from their last position to the new one, in thousandths;
 * [moves] counts their moves. It asks for frames only while [isOn] and a sprite is on its way.
 */
@Composable
internal fun rememberSpriteGlide(map: Any, moves: () -> Int, isOn: Boolean): State<Int> {
  val permille = remember(map) { mutableIntStateOf(AT_THE_NEW_POSITION) }
  LaunchedEffect(map, isOn) {
    permille.intValue = AT_THE_NEW_POSITION
    if (!isOn) return@LaunchedEffect
    val clock = GlideClock()
    var seen = moves()
    snapshotFlow(moves).drop(1).collect { changed ->
      // the loop below may have taken this move already
      if (changed == seen) return@collect
      do {
        val settled = withFrameNanos { now ->
          if (moves() != seen) {
            seen = moves()
            clock.moved(now)
          }
          permille.intValue = clock.permilleAt(now)
          clock.isSettled(now)
        }
      } while (!settled)
    }
  }
  return permille
}
