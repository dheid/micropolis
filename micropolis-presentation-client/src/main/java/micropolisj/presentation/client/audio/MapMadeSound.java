package micropolisj.presentation.client.audio;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.setting.GameMode;

/**
 * The small machine that rattles while a new map is made and ends with a pling ({@code map-made}).
 * It follows the mode the new city will have, whatever city is played while the player browses, and
 * it only asks for the sound, so that it never delays the map.
 */
@RequiredArgsConstructor
public final class MapMadeSound implements Runnable {
  private static final NamedSound MAP_MADE = new NamedSound("map-made", SoundFamily.BUILDING);

  private final CitySounds sounds;
  private final Supplier<GameMode> newCityMode;

  @Override
  public void run() {
    if (newCityMode.get() == GameMode.MODERN) {
      sounds.playModern(MAP_MADE);
    }
  }
}
