package micropolisj.presentation.client.audio;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;
import lombok.RequiredArgsConstructor;

/** Keeps the same sound from being played again right after itself. */
@RequiredArgsConstructor
public final class SoundPacing {
  private final LongSupplier milliseconds;

  // by name, so that the variants of a sound count as one
  private final Map<String, Long> playedAt = new HashMap<>();

  /** Whether the sound may be played now, which counts as playing it. */
  boolean letsThrough(NamedSound sound) {
    long now = milliseconds.getAsLong();
    Long last = playedAt.get(sound.name());
    if (last != null && now - last < sound.family().minimumDistance().toMillis()) {
      return false;
    }
    playedAt.put(sound.name(), now);
    return true;
  }
}
