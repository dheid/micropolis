package micropolisj.foundation.audio;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * The kinds of sound effects, the most important first, so that {@code compareTo} orders them by
 * importance.
 */
@RequiredArgsConstructor
@Accessors(fluent = true)
public enum SoundFamily {
  // the distances are tuning values: long enough that a repetition is not heard as one harsh burst
  DISASTER(Duration.ofMillis(250), /* neverDropped= */ true),
  WARNING(Duration.ofSeconds(2), /* neverDropped= */ true),
  NEWS(Duration.ofSeconds(2), /* neverDropped= */ false),
  BUILDING(Duration.ofMillis(60), /* neverDropped= */ false),
  INTERFACE(Duration.ofMillis(100), /* neverDropped= */ false),
  AMBIENCE(Duration.ofMillis(500), /* neverDropped= */ false);

  /** How long after a sound the same sound is not played again. */
  @Getter private final Duration minimumDistance;

  /** Whether a sound of this family takes the place of another when no more can play. */
  @Getter private final boolean neverDropped;
}
