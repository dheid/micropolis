package micropolisj.presentation.compose.film

import java.time.LocalTime
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.compose.picture.MapSection

/**
 * What a film of the map shows: the tiles of [section], with the [effects] that are switched on as
 * far as the [mode] of the city has them, [framesPerSecond] frames for a second, in the light of
 * the [time] of day. The simulation animates the city every [tickMillis] of the film, which is what
 * the bolt of zones without power blinks by.
 */
public data class FilmShot(
  val section: MapSection,
  val effects: Set<EffectSwitch>,
  val mode: GameMode,
  val framesPerSecond: Int,
  val time: LocalTime,
  val tickMillis: Int,
)
