package micropolisj.presentation.client.loop;

/** What happens to the main window, reported by the front end for the game to react. */
public interface WindowEvents {
  /** The window shows for the first time. */
  void shown();

  /** The player asks to close the window; the game decides whether it closes. */
  void closeRequested();

  /** The window became the active one, or another window did. */
  void activeChanged(boolean active);

  /** One of the windows of the game is the active one, or none is. */
  void foregroundChanged(boolean foreground);

  /** The window was minimized, or shows again. */
  void minimizedChanged(boolean minimized);

  /** The window moved, changed its size or was maximized or restored. */
  void boundsChanged();
}
