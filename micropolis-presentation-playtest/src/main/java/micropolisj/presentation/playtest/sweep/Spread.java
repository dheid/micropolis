package micropolisj.presentation.playtest.sweep;

import com.google.common.math.DoubleMath;
import com.google.common.math.Quantiles;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/** How the values of the seeds spread: the least, the quartiles and the most, as whole numbers. */
public record Spread(int min, int q1, int median, int q3, int max) {

  /** The spread of at least one value. */
  public static Spread over(List<Integer> values) {
    Map<Integer, Double> quartiles = Quantiles.quartiles().indexes(0, 1, 2, 3, 4).compute(values);
    return new Spread(
        rounded(quartiles, 0),
        rounded(quartiles, 1),
        rounded(quartiles, 2),
        rounded(quartiles, 3),
        rounded(quartiles, 4));
  }

  /** Rounds a half away from zero, so that swapping two compared scripts only turns the signs. */
  private static int rounded(Map<Integer, Double> quartiles, int index) {
    return DoubleMath.roundToInt(quartiles.getOrDefault(index, Double.NaN), RoundingMode.HALF_UP);
  }
}
