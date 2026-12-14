// The window of the Swing front end with its controllers, and the launcher of the game.
module micropolis.gui {
  requires micropolis.client;
  requires micropolis.engine;
  requires micropolis.gui.subsystems;
  requires micropolis.gui.views;
  requires java.desktop;
  requires static lombok;
  requires static org.jspecify;
}
