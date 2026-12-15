package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.gui.panel.DemandIndicator;
import micropolisj.gui.panel.EvaluationPane;
import micropolisj.gui.panel.GraphsPane;

/** Shows another city in a panel, as the main window does when the city is replaced. */
public final class CityReplacement {

  private CityReplacement() {}

  public static void show(DemandIndicator view, City city) {
    view.setCity(city.getDemand(), city.getCityEvents());
  }

  public static void show(EvaluationPane view, City city) {
    view.setCity(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }

  public static void show(GraphsPane view, City city) {
    view.setCity(city.getHistory(), city.getCityEvents());
  }
}
