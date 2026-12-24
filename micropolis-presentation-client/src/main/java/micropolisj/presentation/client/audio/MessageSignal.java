package micropolisj.presentation.client.audio;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;

/**
 * The tones of the news and the kinds of disasters, each with a sound of its own, and how long the
 * same message stays silent after it was heard.
 */
@RequiredArgsConstructor
@Accessors(fluent = true)
enum MessageSignal {
  GOOD("news-good", SoundFamily.NEWS, MessageSignal.YEAR),
  WISH("news-wish", SoundFamily.NEWS, MessageSignal.YEAR),
  WARNING("news-warning", SoundFamily.WARNING, MessageSignal.YEAR),
  // the player has to act, so the reminder comes sooner
  URGENT("news-urgent", SoundFamily.WARNING, MessageSignal.QUARTER),
  GOAL("news-milestone", SoundFamily.NEWS, MessageSignal.YEAR),

  // the musical signals: how long each plays its music, and how long it is heard with its reverb
  MILESTONE("milestone", Duration.ofMillis(2_500), Duration.ofMillis(3_400)),
  SCENARIO_WON("scenario-won", Duration.ofSeconds(4), Duration.ofMillis(4_800)),
  SCENARIO_LOST("scenario-lost", Duration.ofMillis(3_500), Duration.ofMillis(4_500)),

  // each disaster is news in itself, so another one of its kind is heard a season later
  DISASTER_FIRE("disaster-fire", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_FLOOD("disaster-flood", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_TORNADO("disaster-tornado", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_EARTHQUAKE("disaster-earthquake", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_MELTDOWN("disaster-meltdown", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_CRASH("disaster-crash", SoundFamily.DISASTER, MessageSignal.QUARTER),
  DISASTER_RIOT("disaster-riot", SoundFamily.DISASTER, MessageSignal.QUARTER);

  // in city time, which counts weeks, 48 to the year
  private static final int YEAR = 48;
  private static final int QUARTER = YEAR / 4;

  private final String file;
  private final SoundFamily family;

  /** The city time that has to pass before the same message is heard again. */
  @Getter private final int weeksApart;

  /** How long the music makes room for the sound, zero for all but the musical signals. */
  @Getter private final Duration musicalPart;

  /** How long a musical signal is heard, from its first note to the end of its reverb. */
  @Getter private final Duration wholeLength;

  /** A sound that the music does not make room for. */
  MessageSignal(String file, SoundFamily family, int weeksApart) {
    this(file, family, weeksApart, Duration.ZERO, Duration.ZERO);
  }

  /** A musical signal. */
  MessageSignal(String file, Duration musicalPart, Duration wholeLength) {
    this(file, SoundFamily.SIGNAL, YEAR, musicalPart, wholeLength);
  }

  NamedSound sound() {
    return new NamedSound(file, family);
  }

  /** Whether it is a short piece of music, which the music makes room for. */
  boolean isMusical() {
    return family == SoundFamily.SIGNAL;
  }

  /**
   * Whether it would spoil a musical signal that plays: another one would, and so would the melody
   * of a reached goal, which often comes with a milestone, because a big city is a goal too.
   */
  boolean clashesWithMusicalSignal() {
    return isMusical() || this == GOAL;
  }

  /**
   * Where the sound is heard from: a disaster from the place of its report, except an earthquake,
   * which shakes the whole city; all else from the middle.
   */
  @Nullable CityLocation placeOf(@Nullable CityLocation reported) {
    return family == SoundFamily.DISASTER && this != DISASTER_EARTHQUAKE ? reported : null;
  }

  /** Whether the sound takes the place of the explosions that the engine asks for with it. */
  boolean standsForExplosions() {
    return this == DISASTER_EARTHQUAKE || this == DISASTER_MELTDOWN || this == DISASTER_CRASH;
  }
}
