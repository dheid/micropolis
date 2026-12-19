package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.setting.DisplaySwitch;

/** The View menu: the zoom of the map, how it is drawn and what the game shows besides it. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ViewMenu {
  private final MenuCommands commands;
  private final MenuState state;
  private final MenuActions actions;
  private final MapZoom zoom;

  MenuGroup build() {
    List<MenuEntry> entries = new ArrayList<>();
    entries.add(commands.plain("menu.view.zoom_in", () -> zoom.step(1)));
    entries.add(commands.plain("menu.view.zoom_out", () -> zoom.step(-1)));
    entries.add(new MenuSeparator());
    entries.add(check("smooth_scaling", state.isSmoothScaling()));
    entries.add(new MenuSeparator());
    for (DisplaySwitch part : DisplaySwitch.values()) {
      entries.add(check(part.getKey(), !state.getSwitchedOff().contains(part)));
    }
    entries.add(check("chalk_overlay", state.isChalkShown()));
    return MenuCommands.group("menu.view", entries);
  }

  private MenuCommand check(String name, boolean selected) {
    String key = "menu.view." + name;
    return commands.check(key, selected, actions.get(key));
  }
}
