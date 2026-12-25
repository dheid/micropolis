package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class MeasureBoardTest {
  private final City city = new City(new Random(1));
  private final ChosenMeasures chosen = new ChosenMeasures(new FakePreferenceStore());
  private final MeasureBoard board =
      new MeasureBoard(
          chosen, YearlyValues.follow(MeasuredCities.partsOf(city)), city.getCityEvents());
  private final AtomicInteger changes = new AtomicInteger();

  @Test
  void showsTheChosenMeasures() {
    chosen.choose(CityMeasure.CRIME);

    assertThat(board.standings())
        .extracting(MeasureStanding::measure)
        .containsExactly(CityMeasure.CRIME);
  }

  @Test
  void tellsOfAChoice() {
    board.subscribe(changes::incrementAndGet);

    chosen.choose(CityMeasure.CRIME);
    chosen.remove(CityMeasure.CRIME);

    assertThat(changes).hasValue(2);
  }

  @Test
  void tellsOfAnEvaluation() {
    board.subscribe(changes::incrementAndGet);

    city.getEvaluation().cityEvaluation();

    assertThat(changes).hasValue(1);
  }

  @Test
  void isToldNothingAfterTheUndo() {
    board.subscribe(changes::incrementAndGet).run();

    chosen.choose(CityMeasure.CRIME);
    city.getEvaluation().cityEvaluation();

    assertThat(changes).hasValue(0);
  }

  @Test
  void letsGoOfTheListenerAfterTheUndo() {
    assertThat(subscribeAndUndo().isReleased()).isTrue();
  }

  private ReleaseProbe subscribeAndUndo() {
    AtomicInteger seen = new AtomicInteger();
    board.subscribe(seen::incrementAndGet).run();
    return new ReleaseProbe(seen);
  }
}
