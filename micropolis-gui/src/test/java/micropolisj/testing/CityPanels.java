package micropolisj.testing;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JScrollPane;
import micropolisj.client.sample.SampleCity;
import micropolisj.client.scenario.ShippedScenario;
import micropolisj.engine.City;
import micropolisj.engine.scenario.Scenario;
import micropolisj.gui.dialog.BudgetPanel;
import micropolisj.gui.dialog.GeneratedMaps;
import micropolisj.gui.dialog.NewMap;
import micropolisj.gui.dialog.SampleCityPanel;
import micropolisj.gui.dialog.ScenarioPanel;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.panel.MiniMapPanel;
import micropolisj.gui.panel.NotificationPane;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.render.OverlayMapView;

/** The panels and views of a city, built from its parts as the main window does. */
public final class CityPanels {

  private CityPanels() {}

  public static BudgetPanel budgetPanel(City city, Runnable onClose) {
    return new BudgetPanel(city.getBudget(), city.getBudgetNumbers(), city.getSettings(), onClose);
  }

  public static EvaluationPane evaluationPane(City city) {
    return new EvaluationPane(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }

  public static GraphsPane graphsPane(City city) {
    return new GraphsPane(city.getHistory(), city.getCityEvents());
  }

  public static NotificationPane notificationPane(City city) {
    return new NotificationPane(city.getMapSource());
  }

  public static MicropolisDrawingArea drawingArea(City city) {
    return new MicropolisDrawingArea(city.getMapSource());
  }

  public static OverlayMapView overlayMapView(City city) {
    return new OverlayMapView(city.getMapSource());
  }

  public static MiniMapPanel miniMapPanel(
      City city, MicropolisDrawingArea map, JScrollPane scroll) {
    return new MiniMapPanel(city.getMapSource(), map, scroll);
  }

  public static Supplier<NewMap> generatedMaps(Supplier<City> cities, Consumer<City> onPlay) {
    return new GeneratedMaps(cities, onPlay);
  }

  public static ScenarioPanel scenarioPanel(
      Supplier<City> cities, Consumer<Scenario> onStart, Runnable onCancel) {
    return new ScenarioPanel(
        scenario -> {
          City city = cities.get();
          ShippedScenario.startIn(city.getStorage(), scenario);
          return city.getMapSource();
        },
        onStart,
        onCancel);
  }

  public static SampleCityPanel sampleCityPanel(
      Supplier<City> cities, Consumer<SampleCity> onOpen, Runnable onCancel) {
    return new SampleCityPanel(
        sample -> {
          City city = cities.get();
          sample.loadInto(city.getStorage());
          return city.getMapSource();
        },
        onOpen,
        onCancel);
  }
}
