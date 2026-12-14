package micropolisj.testing;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JScrollPane;
import micropolisj.engine.Micropolis;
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
import micropolisj.gui.render.MapSource;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.render.OverlayMapView;
import micropolisj.gui.sample.SampleCity;
import micropolisj.gui.scenario.ShippedScenario;

/** The panels and views of a city, built from its parts as the main window does. */
public final class CityPanels {

  private CityPanels() {}

  public static BudgetPanel budgetPanel(Micropolis city, Runnable onClose) {
    return new BudgetPanel(city.getBudget(), city::generateBudget, city.getSettings(), onClose);
  }

  public static EvaluationPane evaluationPane(Micropolis city) {
    return new EvaluationPane(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }

  public static GraphsPane graphsPane(Micropolis city) {
    return new GraphsPane(city.getHistory(), city.getCityEvents());
  }

  public static NotificationPane notificationPane(Micropolis city) {
    return new NotificationPane(MapSource.from(city));
  }

  public static MicropolisDrawingArea drawingArea(Micropolis city) {
    return new MicropolisDrawingArea(MapSource.from(city));
  }

  public static OverlayMapView overlayMapView(Micropolis city) {
    return new OverlayMapView(MapSource.from(city));
  }

  public static MiniMapPanel miniMapPanel(
      Micropolis city, MicropolisDrawingArea map, JScrollPane scroll) {
    return new MiniMapPanel(MapSource.from(city), map, scroll);
  }

  public static Supplier<NewMap> generatedMaps(
      Supplier<Micropolis> cities, Consumer<Micropolis> onPlay) {
    return new GeneratedMaps(cities, onPlay);
  }

  public static ScenarioPanel scenarioPanel(
      Supplier<Micropolis> cities, Consumer<Scenario> onStart, Runnable onCancel) {
    return new ScenarioPanel(
        scenario -> {
          Micropolis city = cities.get();
          ShippedScenario.startIn(city, scenario);
          return MapSource.from(city);
        },
        onStart,
        onCancel);
  }

  public static SampleCityPanel sampleCityPanel(
      Supplier<Micropolis> cities, Consumer<SampleCity> onOpen, Runnable onCancel) {
    return new SampleCityPanel(
        sample -> {
          Micropolis city = cities.get();
          sample.loadInto(city);
          return MapSource.from(city);
        },
        onOpen,
        onCancel);
  }
}
