package micropolisj.presentation.compose.map.layers

/**
 * The parts of the large map, in the order in which they are drawn, grouped by what changes them.
 * Each has a graphics layer of its own, so that a tick of a clock runs the draw code of its group
 * only. What changes all of them (the view, the light of the day, an earthquake) redraws all.
 */
internal enum class MapGroup(
  /** Whether the group stays sharp above the post effects. */
  val isAboveEffects: Boolean = false,
  /**
   * Whether the group may be kept as a texture: it draws with plain source-over only, so that drawn
   * apart and then over the groups below it looks as when drawn onto them.
   */
  val isKeepable: Boolean = false,
) {
  /**
   * The tiles and the variation of the ground: changed tiles, the next images of the loops and
   * their blend, the dark windows.
   */
  TILES(isKeepable = true),
  /** Water depth and the shadows of the buildings: changed tiles and the glitter of the water. */
  GROUND(isKeepable = true),
  /** Cloud shadows and smog: the drift of the clouds, which leaves the ground below as it is. */
  SHADE,
  /** Flow lines, fire, radiation, lamps, mirror and bounces: their own clocks. */
  LIGHTS,
  /** The planned tiles of a stroke: the tool. */
  PLANNED(isAboveEffects = true),
  /** Cars and sprites: the traffic and the glide of the sprites. */
  MOVERS,
  /** The clouds high up: their drift and the cursor, around which they fade. */
  SKY,
  /** Signs, reach, route, chalk and cursor: the player and the pulse of the preview. */
  MARKS(isAboveEffects = true),
}
