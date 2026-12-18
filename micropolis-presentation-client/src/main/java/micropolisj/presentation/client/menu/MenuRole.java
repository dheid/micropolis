package micropolisj.presentation.client.menu;

/**
 * What a menu command is to the system: macOS shows the commands of the application in its
 * application menu, where every program has them, instead of in the menus of the game.
 */
public enum MenuRole {
  /** A command of the game. */
  ORDINARY,
  /** Shows what the program is. */
  ABOUT,
  /** Opens the settings. */
  SETTINGS,
  /** Ends the program. */
  QUIT;

  /** The role of the command with the bundle {@code key}. */
  static MenuRole ofKey(String key) {
    return switch (key) {
      case "menu.help.about" -> ABOUT;
      case "menu.options.settings" -> SETTINGS;
      case "menu.game.exit" -> QUIT;
      default -> ORDINARY;
    };
  }
}
