package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/**
 * The submenu of the mode of the city: the modes, and below them the rules of the modern mode,
 * which the player can switch one by one while the city is modern.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ModeMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;

  static String keyOf(GameMode mode) {
    return "menu.options.mode." + mode.name().toLowerCase(Locale.ROOT);
  }

  static String keyOf(CityRule rule) {
    return "rule." + rule.name();
  }

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    for (GameMode mode : GameMode.values()) {
      String key = keyOf(mode);
      entries.add(commands.radio(key, state.getOptions().mode() == mode, actions.get(key)));
    }
    entries.add(new MenuSeparator());
    boolean modern = state.getOptions().mode() == GameMode.MODERN;
    for (CityRule rule : CityRule.values()) {
      String key = keyOf(rule);
      entries.add(
          commands.check(key, state.getOptions().has(rule), actions.get(key)).withEnabled(modern));
    }
    return MenuCommands.group("menu.options.mode", entries);
  }
}
