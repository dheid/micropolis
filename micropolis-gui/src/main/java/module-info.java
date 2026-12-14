// The Swing front end of the game.
import micropolisj.painter.SwingCityPainter;
import micropolisj.playtest.picture.CityPainter;

module micropolis.gui {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires micropolis.engine;
  requires micropolis.playtest;
  requires java.desktop;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;

  // FlatLaf reads the colors of the themes from the files next to their classes
  opens micropolisj.gui.platform to
      com.formdev.flatlaf;

  provides CityPainter with
      SwingCityPainter;
}
