package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import kotlin.math.abs
import micropolisj.presentation.compose.effect.FakePollution
import micropolisj.presentation.compose.effect.smogPicture

internal const val SMOG_VIEW: Int = 400

/** The cells of the pollution overlay of a city of 120 by 100 tiles. */
private const val CELL_COLUMNS = 60
private const val CELL_ROWS = 50

private const val CHANNELS = 3
private const val CHANNEL_BITS = 8
private const val CHANNEL_MASK = 0xff

/** Where all cells left of [polluted] columns are full of pollution. */
internal fun pollutionLeftOf(polluted: Int): FakePollution =
  FakePollution(CELL_COLUMNS, CELL_ROWS) { column, _ -> if (column < polluted) 255 else 0 }

/** The map of [layer] under the haze of [polluted] cell columns, drawn by the shader or not. */
internal fun smogView(
  layer: MapLayer,
  polluted: Int?,
  byShader: Boolean = false,
  origin: IntOffset = IntOffset.Zero,
): BufferedImage {
  val smog = polluted?.let { smogPicture(pollutionLeftOf(it)) }
  val scene = sceneOf(layer, origin, sprites = emptyArray(), smog = smog, smogByShader = byShader)
  return rendered(scene, SMOG_VIEW, SMOG_VIEW)
}

/** The largest difference of a color channel of the pixels at [x] and [y]. */
internal fun difference(a: BufferedImage, b: BufferedImage, x: Int, y: Int): Int =
  (0 until CHANNELS).maxOf { channel ->
    val shift = channel * CHANNEL_BITS
    abs((a.getRGB(x, y) shr shift and CHANNEL_MASK) - (b.getRGB(x, y) shr shift and CHANNEL_MASK))
  }
