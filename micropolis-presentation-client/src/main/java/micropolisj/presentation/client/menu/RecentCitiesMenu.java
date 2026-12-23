package micropolisj.presentation.client.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.persistence.CityFiles;

/** The submenu of the cities played last. */
@RequiredArgsConstructor
final class RecentCitiesMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;
  private final CityFiles files;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    List<String> recent = state.getRecentCities();
    for (int index = 0; index < recent.size(); index++) {
      entries.add(recentCity(index, recent.get(index)));
    }
    if (entries.isEmpty()) {
      entries.add(MenuCommands.placeholder("menu.game.recent_cities_none"));
    } else {
      entries.add(new MenuSeparator());
      entries.add(
          commands.plain(
              "menu.game.recent_cities_clear", actions.get("menu.game.recent_cities_clear")));
    }
    return MenuCommands.group("menu.game.recent_cities", entries);
  }

  /** Opens the city by Ctrl and its number, the tenth by Ctrl+0. */
  private MenuEntry recentCity(int index, String path) {
    File file = new File(path);
    return commands.named(
        "menu.game.recent_cities",
        file.getName(),
        MenuCommands.shortcut("menu.game.recent_cities." + (index + 1)),
        () -> files.openRecent(file));
  }
}
