package micropolisj.presentation.client.audio;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import micropolisj.foundation.audio.SoundFamily;

/**
 * The tones of the news, each with a sound of its own, and how long the same message stays silent
 * after it was heard.
 */
@RequiredArgsConstructor
@Accessors(fluent = true)
enum MessageSignal {
  GOOD("news-good", SoundFamily.NEWS, MessageSignal.YEAR),
  WISH("news-wish", SoundFamily.NEWS, MessageSignal.YEAR),
  WARNING("news-warning", SoundFamily.WARNING, MessageSignal.YEAR),
  // the player has to act, so the reminder comes sooner
  URGENT("news-urgent", SoundFamily.WARNING, MessageSignal.QUARTER),
  MILESTONE("news-milestone", SoundFamily.NEWS, MessageSignal.YEAR);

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
}
