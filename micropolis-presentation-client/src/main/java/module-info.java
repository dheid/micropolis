// The presentation of the game without a UI toolkit: what a front end shows, stores and asks,
// whatever draws it. ClientArchitectureTest keeps every UI toolkit out of it.
module micropolis.presentation.client {
  requires com.google.common;
  requires micropolis.gameplay;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.client.audio;
  exports micropolisj.client.persistence;
  exports micropolisj.client.prompt;
  exports micropolisj.client.sample;
  exports micropolisj.client.scenario;
  exports micropolisj.client.setting;
  exports micropolisj.client.text;
}
