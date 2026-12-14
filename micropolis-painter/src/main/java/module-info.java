// Draws the pictures of the headless playtest with the drawing code of the Swing front end; the
// only
// module that knows both adapters.
import micropolisj.painter.SwingCityPainter;
import micropolisj.playtest.picture.CityPainter;

module micropolis.painter {
  requires com.google.common;
  requires java.desktop;
  requires micropolis.engine;
  requires micropolis.gui.subsystems;
  requires micropolis.gui.views;
  requires micropolis.playtest;
  requires static org.jspecify;

  provides CityPainter with
      SwingCityPainter;
}
