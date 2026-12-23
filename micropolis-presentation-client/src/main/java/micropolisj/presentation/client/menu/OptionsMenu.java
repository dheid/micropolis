package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameLevel;

/**
 * The Options menu: how the game plays. The difficulty comes first, then what the city does on its
 * own, then the switches of the game and its input; what the game shows is in {@link ViewMenu}.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class OptionsMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    entries.add(difficultyMenu());
    entries.add(new MenuSeparator());
    entries.add(check("auto_budget", state.getOptions().autoBudget()));
    entries.add(check("auto_bulldoze", state.getOptions().autoBulldoze()));
    entries.add(check("auto_goto", state.getOptions().autoGo()));
    entries.add(new MenuSeparator());
    entries.add(new ModeMenu(commands, state, actions).build());
    entries.add(new MenuSeparator());
    entries.add(check("disasters", !state.getOptions().noDisasters()));
    entries.add(check("announce_scenario", state.isAnnouncesScenario()));
    entries.add(check("sound", state.isSoundOn()));
    entries.add(check("music", state.isMusicOn()));
    entries.add(check("pie_menu", state.isPieMenu()));
    return MenuCommands.group("menu.options", entries);
  }

  private MenuCommand check(String name, boolean selected) {
    String key = "menu.options." + name;
    return commands.check(key, selected, actions.get(key));
  }

  private MenuGroup difficultyMenu() {
    List<MenuEntry> levels = new ArrayList<>();
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      levels.add(
          commands.radio(
              "menu.difficulty." + level,
              state.getOptions().gameLevel() == level,
              actions.get("menu.difficulty." + level)));
    }
    return MenuCommands.group("menu.difficulty", levels);
  }
}
