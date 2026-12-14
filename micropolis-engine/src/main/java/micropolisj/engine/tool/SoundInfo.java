package micropolisj.engine.tool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.event.Sound;
import micropolisj.foundation.map.CityLocation;

/** A sound and the place in the city where it was caused. */
@RequiredArgsConstructor
public class SoundInfo {
  @Getter private final CityLocation location;
  @Getter private final Sound sound;
}
