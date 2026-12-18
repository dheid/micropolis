package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.presentation.views.panel.EvaluationPane;

/** Shows another city in a panel, as the main window does when the city is replaced. */
public final class CityReplacement {

  private CityReplacement() {}

  public static void show(EvaluationPane view, City city) {
    view.setCity(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
  }
}
