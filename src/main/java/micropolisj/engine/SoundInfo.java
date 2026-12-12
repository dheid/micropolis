package micropolisj.engine;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SoundInfo {
  @Getter private final int x;
  @Getter private final int y;
  @Getter private final Sound sound;
}
