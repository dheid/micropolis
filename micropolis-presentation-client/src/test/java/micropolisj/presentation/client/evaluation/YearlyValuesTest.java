package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class YearlyValuesTest {
  private final YearlyValues values = new YearlyValues();

  private void record(int cityTime, int crime) {
    values.record(cityTime, measure -> crime);
  }

  private MeasureStanding crime() {
    return values.standing(CityMeasure.CRIME);
  }

  @Test
  void knowsNoTrendRightAfterLoading() {
    record(100, 80);

    assertThat(crime()).isEqualTo(new MeasureStanding(CityMeasure.CRIME, 80, Trend.UNKNOWN));
  }

  @Test
  void comparesAnEvaluationWithTheOneAYearBefore() {
    record(100, 0);
    record(144, 80);
    record(192, 60);

    assertThat(crime()).isEqualTo(new MeasureStanding(CityMeasure.CRIME, 60, Trend.BETTER));
  }

  @Test
  void doesNotTakeTheValuesOfALoadedCityForLastYear() {
    record(96, 0);
    record(144, 60);

    assertThat(crime().trend()).isEqualTo(Trend.UNKNOWN);
  }

  @Test
  void keepsLastYearWhenTheSameMomentIsShownAgain() {
    record(0, 0);
    record(48, 60);
    record(96, 0);
    record(96, 80);

    assertThat(crime()).isEqualTo(new MeasureStanding(CityMeasure.CRIME, 80, Trend.WORSE));
  }

  @Test
  void knowsNoTrendAfterTheCityWentBack() {
    record(0, 0);
    record(48, 60);
    record(96, 80);
    record(48, 60);

    assertThat(crime().trend()).isEqualTo(Trend.UNKNOWN);
  }
}
