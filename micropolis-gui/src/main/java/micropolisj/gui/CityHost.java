package micropolisj.gui;

import micropolisj.engine.Micropolis;

/** The part of the game that shows the city being played. */
interface CityHost {
  Micropolis city();

  void play(Micropolis city);

  void captionChanged(String caption);
}
