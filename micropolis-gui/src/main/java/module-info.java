// The Swing front end of the game.
module micropolis.gui {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires micropolis.engine;
  requires java.desktop;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;

  provides micropolisj.playtest.CityPainter with
      micropolisj.painter.SwingCityPainter;
}
