package micropolisj.presentation.client.game;

/** The windows that menu items open or close. */
public interface MenuWindows extends HelpWindows {
  void newCity();

  void settings();

  void rules();

  void goals();

  void budget();

  void exit();
}
