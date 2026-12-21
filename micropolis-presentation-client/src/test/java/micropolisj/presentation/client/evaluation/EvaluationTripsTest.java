package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.OptionalInt;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The share of the trips that arrive in the evaluation of the modern mode (#1275). */
class EvaluationTripsTest {

  private final FakeTrips trips = new FakeTrips();
  private boolean modern = true;
  private final EvaluationModel model =
      new EvaluationModel(new FakeEvaluation(), () -> 0, new TripShare(trips, () -> modern));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsTheShareInTheModernMode() {
    trips.setArrivedPercent(OptionalInt.of(87));

    assertThat(model.getTripsText()).contains("87%");
  }

  @Test
  void showsNothingInTheClassicMode() {
    modern = false;
    trips.setArrivedPercent(OptionalInt.of(87));

    assertThat(model.getTripsText()).isEmpty();
  }

  @Test
  void showsNoZeroWhileNoShareIsKnown() {
    assertThat(model.getTripsText()).isEmpty();
  }

  @Test
  void showsARiseWithAPlusSign() {
    trips.setArrivedPercent(OptionalInt.of(87));
    trips.setArrivedPercentBefore(OptionalInt.of(80));

    assertThat(model.getTripsChangeText()).contains("+7");
  }

  @Test
  void showsAFallWithAMinusSign() {
    trips.setArrivedPercent(OptionalInt.of(80));
    trips.setArrivedPercentBefore(OptionalInt.of(87));

    assertThat(model.getTripsChangeText()).contains("-7");
  }

  @Test
  void showsNoChangeWithoutAYearBefore() {
    trips.setArrivedPercent(OptionalInt.of(87));

    assertThat(model.getTripsChangeText()).isEmpty();
  }

  @Test
  void showsNoChangeInTheClassicMode() {
    modern = false;
    trips.setArrivedPercent(OptionalInt.of(87));
    trips.setArrivedPercentBefore(OptionalInt.of(80));

    assertThat(model.getTripsChangeText()).isEmpty();
  }
}
