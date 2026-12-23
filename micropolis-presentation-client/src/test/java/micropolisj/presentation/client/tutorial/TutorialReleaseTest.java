package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** A lesson that is over must not keep its city in memory. */
class TutorialReleaseTest {
  private final Tutorial tutorial = new Tutorial();

  private ReleaseProbe startInANewCity() {
    City city = new City(new Random(1));
    city.getSettings().setMode(GameMode.MODERN);
    tutorial.start(SampleLesson.WHOLE, LessonTown.partsOf(city));
    return new ReleaseProbe(city.getCityMap());
  }

  @Test
  void letsGoOfTheCityWhenItIsReplaced() {
    ReleaseProbe map = startInANewCity();

    tutorial.cityReplaced();

    assertThat(map.isReleased()).isTrue();
  }

  @Test
  void isNoLongerToldByTheCityAfterTheEnd() {
    LessonTown town = new LessonTown();
    ReleaseProbe ended = startAndStop(town.getCity());

    // the city lives on, so it must not hold the tutorial
    town.run(1);

    assertThat(ended.isReleased()).isTrue();
  }

  private static ReleaseProbe startAndStop(City city) {
    Tutorial other = new Tutorial();
    other.start(SampleLesson.WHOLE, LessonTown.partsOf(city));
    other.stop();
    return new ReleaseProbe(other);
  }
}
