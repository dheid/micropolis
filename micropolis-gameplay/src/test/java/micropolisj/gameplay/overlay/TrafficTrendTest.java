package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.view.TrafficCourse;
import org.junit.jupiter.api.Test;

class TrafficTrendTest {

  private static final int WARM_UP_UPDATES = 100;
  private static final int SHORT_WHILE = 8;

  private final TrafficMap traffic = new TrafficMap(8, 8);
  private final TrafficTrend trend = new TrafficTrend(traffic.getDensity());

  private void updates(int count, int density) {
    for (int i = 0; i < count; i++) {
      traffic.getDensity().setValue(0, 0, density);
      trend.update(traffic.getDensity());
    }
  }

  @Test
  void aNewCityIsSteady() {
    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void aConstantDensityIsSteady() {
    updates(WARM_UP_UPDATES, 200);

    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void aDensityThatFallsIsEasing() {
    updates(WARM_UP_UPDATES, 200);
    updates(SHORT_WHILE, 0);

    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.EASING);
  }

  @Test
  void aDensityThatRisesIsRising() {
    updates(WARM_UP_UPDATES, 0);
    updates(SHORT_WHILE, 200);

    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.RISING);
  }

  @Test
  void aDensityThatAlternatesIsSteady() {
    for (int i = 0; i < WARM_UP_UPDATES; i++) {
      updates(1, i % 2 == 0 ? 150 : 200);
    }

    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void aTrendIsFoundPerCell() {
    updates(WARM_UP_UPDATES, 200);
    updates(SHORT_WHILE, 0);

    assertThat(trend.trendAt(6, 6)).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void clearingForgetsTheTrend() {
    updates(WARM_UP_UPDATES, 200);
    updates(SHORT_WHILE, 0);
    trend.clear();

    assertThat(trend.trendAt(0, 0)).isEqualTo(TrafficCourse.STEADY);
  }
}
