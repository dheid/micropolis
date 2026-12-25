package micropolisj.presentation.client.game;

/** The windows that menu items open or close. */
public interface MenuWindows extends HelpWindows {
  void newCity();

  void settings();

  void rules();

  void goals();

  /** Opens the list of the best cities of the player. */
  void highscores();

  void budget();

  void exit();
}
