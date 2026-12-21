package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class FrameMeterTest {
  private static final long MILLI = 1_000_000L;
  private static final int HALF_SAMPLE = FrameMeter.SAMPLE_FRAMES / 2;
  private final List<Double> averages = new ArrayList<>();
  private final FrameMeter meter = new FrameMeter(averages::add);

  /** One frame more than the intervals, because an interval needs the frame before it. */
  private void run(int intervals, long millisApart, long startMillis) {
    LongStream.rangeClosed(0, intervals)
        .map(frame -> (startMillis + frame * millisApart) * MILLI)
        .forEach(meter::frameAt);
  }

  @Test
  void reportsTheAverageOfASampleOfFrames() {
    run(FrameMeter.SAMPLE_FRAMES, 30, 0);

    assertThat(averages).containsExactly(30.0);
  }

  @Test
  void reportsNothingBeforeTheSampleIsFull() {
    run(FrameMeter.SAMPLE_FRAMES - 1, 30, 0);

    assertThat(averages).isEmpty();
  }

  @Test
  void startsANewSampleAfterReporting() {
    run(FrameMeter.SAMPLE_FRAMES, 30, 0);
    run(FrameMeter.SAMPLE_FRAMES, 10, 100_000);

    assertThat(averages).containsExactly(30.0, 10.0);
  }

  @Test
  void ignoresTheLongPauseBetweenTwoRunsOfFrames() {
    run(HALF_SAMPLE, 10, 0);
    run(HALF_SAMPLE, 10, 10_000);

    assertThat(averages).containsExactly(10.0);
  }

  @Test
  void countsAFrameThatTakesAWhile() {
    run(FrameMeter.SAMPLE_FRAMES, 100, 0);

    assertThat(averages).containsExactly(100.0);
  }

  @Test
  void ignoresTheSameFrameReportedTwice() {
    LongStream.rangeClosed(0, FrameMeter.SAMPLE_FRAMES)
        .flatMap(frame -> LongStream.of(frame * 30 * MILLI, frame * 30 * MILLI))
        .forEach(meter::frameAt);

    assertThat(averages).containsExactly(30.0);
  }
}
