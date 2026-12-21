package micropolisj.presentation.client.maplook.effect;

import java.util.stream.LongStream;

/** Runs of frames for the tests of effects that step down when the frames are slow. */
final class FrameRuns {
  private static final long NANOS_PER_MILLI = 1_000_000L;

  private FrameRuns() {}

  /** One full sample of frames, each {@code millisApart} after the one before. */
  static void sampleOf(MapEffects effects, long millisApart) {
    LongStream.rangeClosed(0, FrameMeter.SAMPLE_FRAMES)
        .map(frame -> frame * millisApart * NANOS_PER_MILLI)
        .forEach(effects::showFrame);
  }
}
