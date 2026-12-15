// The window of the Swing front end with its controllers, and the launcher of the game.
module micropolis.presentation.window {
  requires micropolis.gameplay;
  requires micropolis.presentation.client;
  requires micropolis.presentation.views;
  requires micropolis.subsystems;
  requires java.desktop;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;
}
