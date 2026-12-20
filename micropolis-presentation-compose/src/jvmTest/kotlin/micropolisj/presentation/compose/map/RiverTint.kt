package micropolisj.presentation.compose.map

import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.presentation.client.maplook.TileTint

internal const val TINT_GREEN: Int = 0xFF00FF00.toInt()

/** Paints the river green, so that a test sees whether a picture has been tinted. */
internal val riverTint: TileTint = TileTint { cell, argb ->
  if (cell == RIVER.code) TINT_GREEN else argb
}
