package micropolisj.testing;

import micropolisj.engine.Micropolis;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;
import micropolisj.gui.render.MapSource;
import micropolisj.gui.render.MicropolisDrawingArea;
import micropolisj.gui.render.OverlayMapView;

/** Shows another city in a view, as the main window does when the city is replaced. */
public final class CityReplacement {

  private CityReplacement() {}

  public static void show(DemandIndicator view, Micropolis city) {
    view.setCity(city.getDemand(), city.getCityEvents());
  }

  public static void show(EvaluationPane view, Micropolis city) {
    view.setCity(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }

  public static void show(GraphsPane view, Micropolis city) {
    view.setCity(city.getHistory(), city.getCityEvents());
  }

  public static void show(OverlayMapView view, Micropolis city) {
    view.setCity(MapSource.from(city));
  }

  public static void show(MicropolisDrawingArea view, Micropolis city) {
    view.setCity(MapSource.from(city));
  }
}
