// The subsystems of the Swing front end below its views: look and platform services, drawing the
// map, sound output. They know no panel, dialog or window.
module micropolis.subsystems {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires transitive micropolis.foundation;
  requires java.desktop;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.subsystem.audio;
  exports micropolisj.subsystem.platform;
  exports micropolisj.subsystem.render;

  // FlatLaf reads the colors of the themes from the files next to their classes
  opens micropolisj.subsystem.platform to
      com.formdev.flatlaf;
}
