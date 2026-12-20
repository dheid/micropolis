package micropolisj.presentation.client.maplook.motion;

import java.util.List;
import java.util.stream.IntStream;

/** The light of a fire, sampled over a minute. */
final class FlickerSamples {
  static final int MILLIS_PER_SECOND = 1000;
  static final int SAMPLE_MILLIS = 10;
  private static final int SECONDS = 60;

  private FlickerSamples() {}

  /** The light of one fire at each sample of a minute. */
  static List<Float> minuteOfLight(int tileX, int tileY) {
    return IntStream.range(0, SECONDS * MILLIS_PER_SECOND / SAMPLE_MILLIS)
        .mapToObj(i -> FireLight.flicker(tileX, tileY, (long) i * SAMPLE_MILLIS))
        .toList();
  }
}
