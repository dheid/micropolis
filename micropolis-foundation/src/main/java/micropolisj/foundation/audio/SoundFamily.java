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
  /**
   * The musical signals. They come first, so that nothing cuts one off while the music is lowered
   * for it; they play one at a time, so they take only one place from the disasters.
   */
  SIGNAL(Duration.ofSeconds(2), /* neverDropped= */ true, /* placed= */ false),
  DISASTER(Duration.ofMillis(250), /* neverDropped= */ true, /* placed= */ true),
  WARNING(Duration.ofSeconds(2), /* neverDropped= */ true, /* placed= */ true),
  NEWS(Duration.ofSeconds(2), /* neverDropped= */ false, /* placed= */ false),
  BUILDING(Duration.ofMillis(60), /* neverDropped= */ false, /* placed= */ true),
  INTERFACE(Duration.ofMillis(100), /* neverDropped= */ false, /* placed= */ false),
  AMBIENCE(Duration.ofMillis(500), /* neverDropped= */ false, /* placed= */ true);

  /** How long after a sound the same sound is not played again. */
  @Getter private final Duration minimumDistance;

  /**
   * Whether a sound of this family must not be missed: it takes the place of another when no more
   * can play, and is heard however far from the view it happens.
   */
  @Getter private final boolean neverDropped;

  /**
   * Whether a sound of this family is heard from the place on the map where it happens; the others
   * come from the middle, wherever they are reported.
   */
  @Getter private final boolean placed;
}
