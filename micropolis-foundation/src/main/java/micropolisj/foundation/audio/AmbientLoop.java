package micropolisj.foundation.audio;

import static com.google.common.base.Preconditions.checkArgument;

import java.net.URL;

/**
 * A layer of the ambience: a file that is repeated without a seam, and how loud it is.
 *
 * @param level the factor for the samples of the file, from 0 (silent) to 1 (as recorded)
 */
public record AmbientLoop(URL file, float level) {
  public AmbientLoop {
    checkArgument(level >= 0 && level <= 1, "level %s is not from 0 to 1", level);
  }
}
