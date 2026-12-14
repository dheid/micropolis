// The subsystems of the Swing front end below its views: look and platform services, drawing the
// map, sound output and input mappings. They know no panel, dialog or window.
module micropolis.gui.subsystems {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires micropolis.client;
  requires micropolis.engine;
  requires java.desktop;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.gui.audio;
  exports micropolisj.gui.input;
  exports micropolisj.gui.platform;
  exports micropolisj.gui.render;

  // FlatLaf reads the colors of the themes from the files next to their classes
  opens micropolisj.gui.platform to
      com.formdev.flatlaf;
}
