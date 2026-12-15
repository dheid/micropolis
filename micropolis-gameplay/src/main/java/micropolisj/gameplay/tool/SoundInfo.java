package micropolisj.gameplay.tool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.Sound;

/** A sound and the place in the city where it was caused. */
@RequiredArgsConstructor
public class SoundInfo {
  @Getter private final CityLocation location;
  @Getter private final Sound sound;
}
