package micropolisj.engine;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** A sound and the place in the city where it was caused. */
@RequiredArgsConstructor
public class SoundInfo {
  @Getter private final int x;
  @Getter private final int y;
  @Getter private final Sound sound;
}
