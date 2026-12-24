package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.GraphicsSet

/** The edge of a tile in the pictures of the fine sets, in pixels. */
internal const val FINE_TILE = 32

/** Terrain tiles and one sprite frame whose four quarters of a tile have a color each. */
internal val fineSet = GraphicsSet("test-32", FINE_TILE)

/** The colors of the quarters of [fineSet]: top left, top right, bottom left, bottom right. */
internal val QUARTERS =
  listOf(0xFFFF0000.toInt(), 0xFF00FF00.toInt(), 0xFF0000FF.toInt(), 0xFFFFFF00.toInt())

/**
 * Terrain tiles with one light line on dark ground: tile n below 32 the column n, tile n from 32
 * the row n - 32. The sprite frames 0 and 1 have a light column too.
 */
internal val lineSet = GraphicsSet("test-lines", FINE_TILE)

/**
 * Gray houses with height pictures: the left half of house 0 is a roof 10 pixels high, house 1 is
 * flat, and on house 2 a chimney 22 pixels high stands in the columns 10 to 15 with its foot at row
 * 30. The other houses are flat too, and no other sheet has heights.
 */
internal val shapeSet = GraphicsSet("test-shapes", FINE_TILE)

/** A fine set without a picture of its own, so that every classic one stands in. */
internal val emptyFineSet = GraphicsSet("no-such-set", FINE_TILE)

/** The pixels of the square of [size] at [x] and [y], row by row. */
internal fun BufferedImage.square(x: Int, y: Int, size: Int): IntArray =
  getRGB(x, y, size, size, null, 0, size)

/** The pixels of a tile [size] large with the color of each quarter of [fineSet]. */
internal fun quarters(size: Int): IntArray =
  IntArray(size * size) { QUARTERS[it / size / (size / 2) * 2 + it % size / (size / 2)] }

/** The picture row by row of [width] with each pixel as two by two. */
internal fun IntArray.doubled(width: Int): IntArray =
  IntArray(size * 4) { this[it / (2 * width) / 2 * width + it % (2 * width) / 2] }
