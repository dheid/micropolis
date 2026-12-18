// Draws the pictures of the headless playtest with the drawing code of the Swing front end; the
// only
// module that knows both adapters.
import micropolisj.presentation.painter.SwingCityPainter;
import micropolisj.presentation.playtest.picture.CityPainter;

module micropolis.presentation.painter {
  requires com.google.common;
  requires java.desktop;
  requires micropolis.gameplay;
  requires micropolis.presentation.client;
  requires micropolis.presentation.playtest;
  requires micropolis.presentation.views;
  requires micropolis.subsystems;
  requires static lombok;
  requires static org.jspecify;

  provides CityPainter with
      SwingCityPainter;
}
