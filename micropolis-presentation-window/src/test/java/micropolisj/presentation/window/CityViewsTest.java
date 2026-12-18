package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.views.panel.DemandIndicator;
import micropolisj.presentation.views.panel.MessagesPane;
import micropolisj.presentation.views.panel.StatusPanel;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** A city that was replaced by loading or starting another one must not stay in memory. */
@NullMarked
class CityViewsTest {

  private static CityViews viewsOf(City city) {
    MicropolisDrawingArea map = CityMaps.drawingArea(city);
    CityViews views =
        new CityViews(
            map,
            CityPanels.miniMapPanel(city, map, new JScrollPane(map)),
            CityPanels.evaluationPane(city),
            new DemandIndicator(),
            CityPanels.graphsPane(city),
            CityPanels.notificationBoard(city),
            new MessagesPane(),
            new StatusPanel());
    views.show(city);
    return views;
  }

  private static ShownViews showFirstCity() {
    City city = new City(new Random(1));
    return new ShownViews(viewsOf(city), new ReleaseProbe(city));
  }

  private static ShownViews showFirstCityWithAMessage() {
    City city = new City(new Random(1));
    CityViews views = viewsOf(city);
    views.notification().cityMessage(MicropolisMessage.MONSTER_REPORT, new CityLocation(10, 10));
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
  void showsTheDateOfACityBeforeTheSimulationSteps() {
    City city = new City(new Random(1));

    CityViews views = viewsOf(city);

    assertThat(Arrays.stream(views.status().getComponents()))
        .filteredOn(JLabel.class::isInstance)
        .extracting(label -> ((JLabel) label).getText())
        .contains(GameFormats.date(city.getSimulation().time().getCityTime()));
  }

  @Test
  void clearsTheMessagesOfTheReplacedCity() {
    CityViews views = viewsOf(new City(new Random(1)));
    views.messages().appendCityMessage(MicropolisMessage.MONSTER_REPORT);

    showAnotherCity(views);

    assertThat(views.messages().getText()).isEmpty();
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
