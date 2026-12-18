package micropolisj.presentation.client.menu;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.HashMap;
import java.util.Map;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.SettingsActions;

/**
 * What the items of the menu do that call the game, the window or the settings, by item key. It
 * keeps the actions, not the collaborators, so that the menu depends on nothing it need not change.
 */
final class MenuActions {
  private final Map<String, Runnable> actions = new HashMap<>();

  MenuActions(
      GameActions game,
      SettingsActions preferences,
      MenuWindows windows,
      RecentCities recent,
      MenuState state) {
    actions.put("menu.options.auto_budget", game::toggleAutoBudget);
    actions.put("menu.options.auto_bulldoze", game::toggleAutoBulldoze);
    actions.put("menu.options.auto_goto", game::toggleAutoGo);
    actions.put("menu.options.disasters", game::toggleDisasters);
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      int chosen = level;
      actions.put("menu.difficulty." + level, () -> game.setDifficulty(chosen));
    }
    for (Disaster disaster : MainMenu.DISASTERS) {
      actions.put("menu.disasters." + disaster.name(), () -> game.invoke(disaster));
    }
    actions.put("menu.options.sound", preferences::toggleSound);
    actions.put("menu.options.announce_scenario", preferences::toggleAnnounceScenario);
    actions.put(
        "menu.options.smooth_scaling",
        () -> preferences.setSmoothScaling(!state.isSmoothScaling()));
    actions.put("menu.game.new", windows::newCity);
    actions.put("menu.game.exit", windows::exit);
    actions.put("menu.options.settings", windows::settings);
    actions.put("menu.help.about", windows::about);
    actions.put("menu.help.secrets", windows::secrets);
    actions.put("menu.game.recent_cities_clear", recent::clear);
  }

  Runnable get(String key) {
    return checkNotNull(actions.get(key), "No action for %s", key);
  }
}
