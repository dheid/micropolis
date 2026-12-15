package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.subsystem.render.OverlayMapView;

/** The map views of a city, built from its parts as the main window does. */
public final class CityMaps {

  private CityMaps() {}

  public static MicropolisDrawingArea drawingArea(City city) {
    return new MicropolisDrawingArea(city.getMapSource());
  }

  public static OverlayMapView overlayMapView(City city) {
    return new OverlayMapView(city.getMapSource());
  }
}
