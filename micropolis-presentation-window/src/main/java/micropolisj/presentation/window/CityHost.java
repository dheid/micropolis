package micropolisj.presentation.window;

import micropolisj.engine.City;

/** The part of the game that shows the city being played. */
interface CityHost {
  City city();

  void play(City city);

  void captionChanged(String caption);
}
