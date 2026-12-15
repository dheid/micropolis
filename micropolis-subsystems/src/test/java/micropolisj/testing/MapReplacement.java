package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.subsystem.render.OverlayMapView;

/** Shows another city in a map view, as the main window does when the city is replaced. */
public final class MapReplacement {

  private MapReplacement() {}

  public static void show(OverlayMapView view, City city) {
    view.setCity(city.getMapSource());
  }

  public static void show(MicropolisDrawingArea view, City city) {
    view.setCity(city.getMapSource());
  }
}
