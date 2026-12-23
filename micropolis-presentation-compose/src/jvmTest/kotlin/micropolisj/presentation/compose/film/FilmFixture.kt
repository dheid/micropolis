package micropolisj.presentation.compose.film

import java.time.LocalTime
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.picture.MapSection

/** The edge of the filmed part of the map in tiles, small so that a frame is drawn quickly. */
internal const val TILES: Int = 4

/** The edge of a frame in pixels. */
internal const val EDGE: Int = TILES * TILE

internal const val FRAMES_PER_SECOND: Int = 30

/** Enough frames to see what changes in a second, because each takes the renderer about 9 ms. */
internal const val FEW_FRAMES_PER_SECOND: Int = 10

/** The first column and row of the power plant of the built city. */
internal const val PLANT_COLUMN: Int = 19
internal const val PLANT_ROW: Int = 23

/** A shot of the power plant at noon, with [effects] in a city of [mode]. */
internal fun shotOf(
  effects: Set<EffectSwitch> = emptySet(),
  mode: GameMode = GameMode.MODERN,
  column: Int = PLANT_COLUMN,
  row: Int = PLANT_ROW,
  framesPerSecond: Int = FRAMES_PER_SECOND,
): FilmShot =
  FilmShot(
    MapSection(column, row, TILES, TILES, TILE),
    effects,
    mode,
    framesPerSecond,
    LocalTime.NOON,
    tickMillis = 125,
  )

/**
 * The frames of [millis] of a film of [city], which is closed afterwards; each one as a list of its
 * bytes, because lists are equal when their bytes are and arrays are not.
 */
internal fun framesOf(city: MapSource, shot: FilmShot, millis: Int): List<List<Byte>> {
  val frames = ArrayList<List<Byte>>()
  MapFilm(city, shot).use { film -> film.roll(millis) { frames.add(it.toList()) } }
  return frames
}

/** The pixels of [frame] from the column [from] on, [columns] wide, row by row. */
internal fun strip(frame: List<Byte>, from: Int, columns: Int): List<Byte> =
  (0 until EDGE).flatMap { row ->
    val start = (row * EDGE + from) * BYTES_PER_PIXEL
    frame.subList(start, start + columns * BYTES_PER_PIXEL)
  }

internal const val BYTES_PER_PIXEL: Int = 4
