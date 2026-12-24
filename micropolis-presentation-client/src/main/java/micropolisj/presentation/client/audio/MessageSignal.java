package micropolisj.presentation.client.audio;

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
  MILESTONE("news-milestone", SoundFamily.NEWS, MessageSignal.YEAR),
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

  NamedSound sound() {
    return new NamedSound(file, family);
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
