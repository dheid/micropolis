package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.setting.DisplaySwitch;

/** The Options menu: the difficulty, what the city does on its own and how the game shows it. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class OptionsMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;
  private final MapZoom zoom;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    entries.add(difficultyMenu());
    entries.add(check("auto_budget", state.getOptions().autoBudget()));
    entries.add(check("auto_bulldoze", state.getOptions().autoBulldoze()));
    entries.add(check("auto_goto", state.getOptions().autoGo()));
    entries.add(check("disasters", !state.getOptions().noDisasters()));
    entries.add(check("sound", state.isSoundOn()));
    entries.add(check("announce_scenario", state.isAnnouncesScenario()));
    entries.add(check("pie_menu", state.isPieMenu()));
    for (DisplaySwitch part : DisplaySwitch.values()) {
      entries.add(check(part.getKey(), !state.getSwitchedOff().contains(part)));
    }
    entries.add(check("chalk_overlay", state.isChalkShown()));
    entries.add(new MenuSeparator());
    entries.add(commands.plain("menu.options.settings", actions.get("menu.options.settings")));
    entries.add(check("smooth_scaling", state.isSmoothScaling()));
    entries.add(commands.plain("menu.options.zoom_in", () -> zoom.step(1)));
    entries.add(commands.plain("menu.options.zoom_out", () -> zoom.step(-1)));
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
