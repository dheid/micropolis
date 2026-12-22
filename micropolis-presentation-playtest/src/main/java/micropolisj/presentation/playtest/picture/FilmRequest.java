package micropolisj.presentation.playtest.picture;

import java.time.LocalTime;
import java.util.Set;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.setting.EffectSwitch;

/**
 * One film to make.
 *
 * @param area the tiles of the map to show
 * @param tileSize the pixels per tile
 * @param effects the map effects that are switched on
 * @param framesPerSecond how many frames a second of the film has
 * @param time the time of day, which the day light follows
 * @param speed the speed the game is filmed at
 */
public record FilmRequest(
    TileArea area,
    int tileSize,
    Set<EffectSwitch> effects,
    int framesPerSecond,
    LocalTime time,
    Speed speed) {

  // keeps its own set of the effects
  public FilmRequest {
    effects = Set.copyOf(effects);
  }
}
