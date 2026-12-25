package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

/** How far the runs were when their cities were last written. */
class SeenRunsTest {

  private final SeenRuns seen = new SeenRuns();

  @Test
  void tellsThatARunWasFurther() {
    seen.keep(7, 8);

    assertThat(seen.isBehind(7, 7)).isTrue();
  }

  @Test
  void takesAsManyYearsAsSeen() {
    seen.keep(7, 8);

    assertThat(seen.isBehind(7, 8)).isFalse();
  }

  @Test
  void neverForgetsAYear() {
    seen.keep(7, 8);
    seen.keep(7, 5);

    assertThat(seen.isBehind(7, 7)).isTrue();
  }

  @Test
  void tellsThatTheNumberRose() {
    assertThat(seen.keep(7, 8)).isTrue();
  }

  @Test
  void tellsThatTheNumberDidNotRise() {
    seen.keep(7, 8);

    assertThat(seen.keep(7, 8)).isFalse();
  }

  @Test
  void keepsNoRunWithoutAYear() {
    assertThat(seen.keep(7, 0)).isFalse();
  }

  @Test
  void dropsTheOldestRunForThe201st() {
    LongStream.rangeClosed(1, 201).forEach(run -> seen.keep(run, 2));

    assertThat(new boolean[] {seen.isBehind(1, 1), seen.isBehind(2, 1), seen.isBehind(201, 1)})
        .containsExactly(false, true, true);
  }

  @Test
  void keepsARunThatIsStillPlayedOverAnOlderOne() {
    LongStream.rangeClosed(1, 200).forEach(run -> seen.keep(run, 2));
    seen.keep(1, 2);
    seen.keep(201, 2);

    assertThat(new boolean[] {seen.isBehind(1, 1), seen.isBehind(2, 1)})
        .containsExactly(true, false);
  }
}
