package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JScrollPane;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.panel.MessagesPane;
import micropolisj.gui.panel.MiniMapPanel;
import micropolisj.gui.panel.NotificationPane;
import micropolisj.gui.platform.FakeScheduler;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.testing.ReleaseProbe;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** A city that was replaced by loading or starting another one must not stay in memory. */
@NullMarked
class CityViewsTest {

  private static CityViews viewsOf(Micropolis city) {
    MicropolisDrawingArea map = new MicropolisDrawingArea(city);
    CityViews views =
        new CityViews(
            map,
            new MiniMapPanel(city, map, new JScrollPane(map)),
            new EvaluationPane(city),
            new DemandIndicator(),
            new GraphsPane(city),
            new NotificationPane(city),
            new MessagesPane());
    views.show(city);
    return views;
  }

  private static ShownViews showFirstCity() {
    Micropolis city = new Micropolis(new Random(1));
    return new ShownViews(viewsOf(city), new ReleaseProbe(city));
  }

  private static ShownViews showFirstCityWithAMessage() {
    Micropolis city = new Micropolis(new Random(1));
    CityViews views = viewsOf(city);
    views.notification().showMessage(city, MicropolisMessage.MONSTER_REPORT, 10, 10);
    return new ShownViews(views, new ReleaseProbe(city));
  }

  private static void showAnotherCity(CityViews views) {
    views.show(new Micropolis(new Random(2)));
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
    CityViews views = viewsOf(new Micropolis(new Random(1)));
    views.messages().appendCityMessage(MicropolisMessage.MONSTER_REPORT);

    showAnotherCity(views);

    assertThat(views.messages().getText()).isEmpty();
  }

  @Test
  void releasesTheCityTheSimulationRanOn() {
    assertThat(cityReplacedWhileTheSimulationRuns().isReleased()).isTrue();
  }

  private static ReleaseProbe cityReplacedWhileTheSimulationRuns() {
    AtomicReference<Micropolis> played = new AtomicReference<>(new Micropolis(new Random(1)));
    SimulationLoop simulation =
        new SimulationLoop(new FakeScheduler(), played::get, new GameFixture());
    ReleaseProbe first = new ReleaseProbe(played.get());
    simulation.start();
    simulation.whilePaused(() -> played.set(new Micropolis(new Random(2))));
    return first;
  }
}
