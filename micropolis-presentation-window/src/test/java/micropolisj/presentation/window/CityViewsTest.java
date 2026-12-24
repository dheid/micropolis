package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** A city that was replaced by loading or starting another one must not stay in memory. */
@NullMarked
class CityViewsTest {
  private static final int WEEKS_PER_YEAR = 48;

  private static ShownViews showFirstCity() {
    City city = new City(new Random(1));
    return new ShownViews(viewsOf(city), new ReleaseProbe(city));
  }

  private static ShownViews showFirstCityWithAMessage() {
    City city = new City(new Random(1));
    CityViews views = viewsOf(city);
    views.notification().cityMessage(MicropolisMessage.MONSTER_REPORT, new CityLocation(10, 10), 0);
    return new ShownViews(views, new ReleaseProbe(city));
  }

  private static void showAnotherCity(CityViews views) {
    views.show(new City(new Random(2)));
  }

  @Test
  void releasesTheCityItWasStartedWith() {
    ShownViews shown = showFirstCity();

    showAnotherCity(shown.views());

    assertThat(shown.city().isReleased()).isTrue();
  }

  @Test
  void releasesACityAfterAMessageAboutItWasShown() {
    ShownViews shown = showFirstCityWithAMessage();

    showAnotherCity(shown.views());

    assertThat(shown.city().isReleased()).isTrue();
  }

  @Test
  void clearsTheMessagesOfTheReplacedCity() {
    CityViews views = viewsOf(new City(new Random(1)));
    views.messages().appendCityMessage(MicropolisMessage.MONSTER_REPORT, null);

    showAnotherCity(views);

    assertThat(views.messages().lines()).isEmpty();
  }

  @Test
  void remembersTheStartOfTheYearForTheMiniMapOfTheShownCity() {
    City city = new City(new Random(1));
    CityViews views = viewsOf(city);

    runIntoTheNextYear(city);

    assertThat(views.miniMap().getYearStart().isKnown()).isTrue();
  }

  private static void runIntoTheNextYear(City city) {
    while (city.getSimulation().time().getCityTime() <= WEEKS_PER_YEAR) {
      city.getSimulation().step().animate();
    }
  }

  @Test
  void releasesTheCityTheSimulationRanOn() {
    assertThat(cityReplacedWhileTheSimulationRuns().isReleased()).isTrue();
  }

  private static ReleaseProbe cityReplacedWhileTheSimulationRuns() {
    AtomicReference<City> played = new AtomicReference<>(new City(new Random(1)));
    SimulationLoop simulation =
        new SimulationLoop(
            new FakeScheduler(),
            () -> played.get().getSimulation(),
            () -> played.get().getSettings(),
            new GameFixture());
    ReleaseProbe first = new ReleaseProbe(played.get());
    simulation.start();
    simulation.whilePaused(() -> played.set(new City(new Random(2))));
    return first;
  }
}
