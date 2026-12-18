package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.presentation.views.panel.GraphsPane;

/** Shows another city in a panel, as the main window does when the city is replaced. */
public final class CityReplacement {

  private CityReplacement() {}

  public static void show(GraphsPane view, City city) {
    view.setCity(city.getHistory(), city.getCityEvents());
  }
}
