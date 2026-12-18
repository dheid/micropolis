package micropolisj.testing;

import micropolisj.gameplay.City;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The map views of a city, built from its parts as the main window does. */
public final class CityMaps {

  private CityMaps() {}

  public static MicropolisDrawingArea drawingArea(City city) {
    return new MicropolisDrawingArea(city.getMapSource());
  }
}
