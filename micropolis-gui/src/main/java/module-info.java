// The Swing front end of the game.
module micropolis.gui {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires micropolis.client;
  requires micropolis.engine;
  requires java.desktop;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;

  // the painter of the playtest draws with the views, panels and look of the game; ArchitectureTest
  // keeps every other package out of the front end
  exports micropolisj.gui.dialog;
  exports micropolisj.gui.panel;
  exports micropolisj.gui.platform;
  exports micropolisj.gui.render;

  // FlatLaf reads the colors of the themes from the files next to their classes
  opens micropolisj.gui.platform to
      com.formdev.flatlaf;
}
