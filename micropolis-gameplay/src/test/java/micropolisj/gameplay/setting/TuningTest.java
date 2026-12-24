package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TuningTest {

  @ParameterizedTest
  @EnumSource
  void withoutChangesEveryValueIsItsDefault(Tunable tunable) {
    assertThat(Tuning.DEFAULT.get(tunable)).isEqualTo(tunable.getDefaultValue());
  }

  @Test
  void aChangedValueReplacesTheDefault() {
    assertThat(new Tuning(Map.of(Tunable.ROAD_COST, 15)).get(Tunable.ROAD_COST)).isEqualTo(15);
  }

  @Test
  void theOtherValuesStayTheDefaults() {
    assertThat(new Tuning(Map.of(Tunable.ROAD_COST, 15)).get(Tunable.RAIL_COST)).isEqualTo(20);
  }

  @Test
  void aValueThatIsTheDefaultIsNoChange() {
    assertThat(new Tuning(Map.of(Tunable.ROAD_COST, 10))).isEqualTo(Tuning.DEFAULT);
  }

  @Test
  void tuningsWithTheSameChangesAreEqual() {
    assertThat(new Tuning(Map.of(Tunable.ROAD_COST, 15, Tunable.RAIL_COST, 20)))
        .isEqualTo(new Tuning(Map.of(Tunable.ROAD_COST, 15)));
  }

  @Test
  void laterChangesOfTheGivenMapDoNotReachTheTuning() {
    Map<Tunable, Integer> given = new EnumMap<>(Map.of(Tunable.ROAD_COST, 15));
    Tuning tuning = new Tuning(given);

    given.put(Tunable.ROAD_COST, 16);

    assertThat(tuning.get(Tunable.ROAD_COST)).isEqualTo(15);
  }

  @Test
  void acceptsTheEndsOfTheRange() {
    Map<Tunable, Integer> ends =
        Map.of(
            Tunable.ROAD_COST, Tunable.ROAD_COST.getMinimum(),
            Tunable.RAIL_COST, Tunable.RAIL_COST.getMaximum());

    assertThat(new Tuning(ends).changed()).isEqualTo(ends);
  }

  @Test
  void refusesAValueBelowTheRange() {
    int below = Tunable.ROAD_COST.getMinimum() - 1;

    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Tuning(Map.of(Tunable.ROAD_COST, below)))
        .withMessageContaining("toolCost.road");
  }

  @Test
  void refusesAValueAboveTheRange() {
    int above = Tunable.ROAD_COST.getMaximum() + 1;

    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Tuning(Map.of(Tunable.ROAD_COST, above)))
        .withMessageContaining("toolCost.road");
  }
}
