package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.MapState;
import micropolisj.presentation.client.layout.ShownViews;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.minimap.MapGroup;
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
    for (MapGroup group : MapGroup.values()) {
      entries.add(maps(group));
    }
    entries.add(new MenuSeparator());
    ShownViews shown = state.getShownViews();
    entries.add(commands.plain("menu.view.budget", actions.get("menu.view.budget")));
    entries.add(check("evaluation", shown.evaluation()));
    entries.add(check("graphs", shown.graphs()));
    entries.add(check("tools", shown.tools()));
    entries.add(check("side_panel", shown.sidePanel()));
    entries.add(new MenuSeparator());
    entries.add(check("smooth_scaling", state.isSmoothScaling()));
    entries.add(new MenuSeparator());
    for (DisplaySwitch part : DisplaySwitch.values()) {
      entries.add(check(part.getKey(), !state.getSwitchedOff().contains(part)));
    }
    entries.add(check("chalk_overlay", state.isChalkShown()));
    entries.add(new MenuSeparator());
    entries.add(commands.plain("menu.view.photo_mode", actions.get("menu.view.photo_mode")));
    return MenuCommands.group("menu.view", entries);
  }

  private MenuGroup maps(MapGroup group) {
    List<MenuEntry> entries = new ArrayList<>();
    for (MapState map : group.getStates(state.getOptions().mode())) {
      String key = group.keyOf(map);
      boolean chosen = state.getShownViews().map() == map;
      entries.add(commands.radio(key, chosen, actions.get(key)));
    }
    return MenuCommands.group(group.getKey(), entries);
  }

  private MenuCommand check(String name, boolean selected) {
    String key = "menu.view." + name;
    return commands.check(key, selected, actions.get(key));
  }
}
