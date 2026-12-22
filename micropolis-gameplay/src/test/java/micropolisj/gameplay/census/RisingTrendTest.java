package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** When a series of the history counts as rising (#1290). */
class RisingTrendTest {

  private static final int CRIME_LIMIT = 100;
  private static final int POLLUTION_LIMIT = 60;

  private static boolean rising(int yearAgo, int now, int limit) {
    int[] series = new int[240];
    series[0] = now;
    series[12] = yearAgo;
    return RisingTrend.isRising(series, limit);
  }

  @Test
  void risesFromFortyToFiftyFiveCrime() {
    assertThat(rising(40, 55, CRIME_LIMIT)).isTrue();
  }

  @Test
  void risesByExactlyAQuarterToExactlyHalfTheLimit() {
    assertThat(rising(40, 50, CRIME_LIMIT)).isTrue();
  }

  @Test
  void staysQuietBelowAQuarter() {
    assertThat(rising(50, 55, CRIME_LIMIT)).isFalse();
  }

  @Test
  void staysQuietBelowHalfTheLimit() {
    assertThat(rising(20, 40, CRIME_LIMIT)).isFalse();
  }

  @Test
  void risesFromTwentyFourToThirtyThreePollution() {
    assertThat(rising(24, 33, POLLUTION_LIMIT)).isTrue();
  }

  @Test
  void staysQuietBelowAQuarterOfPollution() {
    assertThat(rising(30, 35, POLLUTION_LIMIT)).isFalse();
  }

  @Test
  void staysQuietBelowHalfThePollutionLimit() {
    assertThat(rising(12, 24, POLLUTION_LIMIT)).isFalse();
  }

  @Test
  void staysQuietWithoutAnEntryOfAYearAgo() {
    int[] series = new int[240];
    Arrays.fill(series, 0, 12, 80);

    assertThat(RisingTrend.isRising(series, CRIME_LIMIT)).isFalse();
  }
}
