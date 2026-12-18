// The subsystems of the front end below its window: platform services and sound output. They know
// no composable or window.
module micropolis.subsystems {
  requires com.google.common;
  requires transitive micropolis.foundation;
  requires java.desktop;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.subsystem.audio;
  exports micropolisj.subsystem.platform;
}
