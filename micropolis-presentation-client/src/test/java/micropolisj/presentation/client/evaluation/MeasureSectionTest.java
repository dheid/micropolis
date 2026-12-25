package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class MeasureSectionTest {
  private final City city = new City(new Random(1));
  private final ChosenMeasures chosen = new ChosenMeasures(new FakePreferenceStore());
  private final MeasureSection section =
      MeasureSection.forCity(chosen, MeasuredCities.partsOf(city));

  @Test
  void writesTheFundsAsMoney() {
    chosen.choose(CityMeasure.FUNDS);

    assertThat(section.rows())
        .extracting(MeasureRow::value)
        .containsExactly(GameFormats.funds(city.getBudget().getTotalFunds()));
  }

  @Test
  void offersEveryMeasureWithItsState() {
    chosen.choose(CityMeasure.CRIME);

    assertThat(section.choices())
        .hasSize(CityMeasure.values().length)
        .contains(new MeasureChoice(CityMeasure.CRIME, /* chosen= */ true))
        .contains(new MeasureChoice(CityMeasure.TRAFFIC, /* chosen= */ false));
  }

  @Test
  void refusesAFourthMeasure() {
    section.choose(CityMeasure.CRIME, /* wanted= */ true);
    section.choose(CityMeasure.TRAFFIC, /* wanted= */ true);
    section.choose(CityMeasure.FUNDS, /* wanted= */ true);

    assertThat(section.choose(CityMeasure.POLLUTION, /* wanted= */ true)).isFalse();
  }

  @Test
  void takesAMeasureBack() {
    chosen.choose(CityMeasure.CRIME);

    section.choose(CityMeasure.CRIME, /* wanted= */ false);

    assertThat(chosen.get()).isEmpty();
  }

  @Test
  void tellsOfAChoice() {
    AtomicInteger changes = new AtomicInteger();
    section.subscribe(changes::incrementAndGet);

    chosen.choose(CityMeasure.CRIME);

    assertThat(changes).hasValue(1);
  }

  @Test
  void letsGoOfTheListenerAfterTheUndo() {
    assertThat(subscribeAndUndo().isReleased()).isTrue();
  }

  private ReleaseProbe subscribeAndUndo() {
    AtomicInteger seen = new AtomicInteger();
    section.subscribe(seen::incrementAndGet).run();
    return new ReleaseProbe(seen);
  }
}
