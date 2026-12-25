package micropolisj.presentation.client.evaluation;

import com.google.common.base.Preconditions;
import java.util.Map;

/**
 * What an evaluation found.
 *
 * @param first whether it is the first reading of the city
 */
record Evaluation(int cityTime, Map<CityMeasure, Integer> values, boolean first) {
  Evaluation {
    values = Map.copyOf(values);
  }

  int valueOf(CityMeasure measure) {
    return Preconditions.checkNotNull(values.get(measure), "%s was not read", measure);
  }
}
