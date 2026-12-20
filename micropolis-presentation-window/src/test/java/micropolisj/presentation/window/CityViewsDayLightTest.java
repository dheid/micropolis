package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.maplook.light.DayLight;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** The map learns the date from the places that show it, so that its light follows the time. */
@NullMarked
class CityViewsDayLightTest {
  private static final int FRAMES_PER_WEEK = 32;
  private final City city = new City(new Random(1));

  private int cityTime() {
    return city.getSimulation().time().getCityTime();
  }

  /** A week has 16 steps of 2 frames each, so 32 frames cross one start of a week. */
  private void advanceOneWeek() {
    for (int frame = 0; frame < FRAMES_PER_WEEK; frame++) {
      city.getSimulation().step().animate();
    }
  }

  @Test
  void theMapKnowsTheDateOfACityWhenItShowsIt() {
    CityViews views = viewsOf(city);
    views.map().setDayLight(true);

    views.show(city);

    assertThat(views.map().getDayLightMix())
        .isEqualTo(DayLight.mixAt(DayLight.partOfDay(cityTime())));
  }

  @Test
  @Timeout(30)
  void theMapFollowsTheDateWhenTheSimulationStepsOn() {
    CityViews views = viewsOf(city);
    views.map().setDayLight(true);
    int start = cityTime();
    advanceOneWeek();
    assumeThat(cityTime()).isEqualTo(start + 1);

    views.showCensus(city);

    assertThat(views.map().getDayLightMix())
        .isEqualTo(DayLight.mixAt(DayLight.partOfDay(cityTime())));
  }
}
