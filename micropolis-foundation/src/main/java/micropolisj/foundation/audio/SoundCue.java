package micropolisj.foundation.audio;

import static com.google.common.base.Preconditions.checkArgument;

import java.net.URL;

/**
 * A sound that is due: the file to play, how important it is and how loud it is.
 *
 * @param level the factor for the samples of the file, from 0 (silent) to 1 (as recorded)
 * @param placement where it is heard from, whose level comes on top of the one of the player
 */
public record SoundCue(URL file, SoundFamily family, float level, SoundPlacement placement) {
  /** A sound that has no place. */
  public SoundCue(URL file, SoundFamily family, float level) {
    this(file, family, level, SoundPlacement.CENTRED);
  }

  public SoundCue {
    checkArgument(level >= 0 && level <= 1, "level %s is not from 0 to 1", level);
  }
}
