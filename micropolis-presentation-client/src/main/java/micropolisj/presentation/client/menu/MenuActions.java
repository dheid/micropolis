package micropolisj.presentation.client.menu;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.HashMap;
import java.util.Map;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.setting.AudioChannel;
import micropolisj.presentation.client.setting.DisplaySwitch;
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
    actions.put(
        "menu.options.pie_menu",
        () -> preferences.change(options -> options.withPieMenu(!options.pieMenu())));
    actions.put(
        OptionsMenu.PREVIEW_KEY,
        () -> preferences.change(options -> options.withToolPreview(!options.toolPreview())));
    actions.put("menu.options.disasters", game::toggleDisasters);
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      int chosen = level;
      actions.put("menu.difficulty." + level, () -> game.setDifficulty(chosen));
    }
    for (GameMode mode : GameMode.values()) {
      actions.put(ModeMenu.keyOf(mode), () -> game.getModes().chooseMode(mode));
    }
    actions.put(ModeMenu.RULES_KEY, windows::rules);
    actions.put(OptionsMenu.GOALS_KEY, windows::goals);
    actions.put("menu.options.sound", () -> preferences.toggle(AudioChannel.SOUND));
    actions.put("menu.options.music", () -> preferences.toggle(AudioChannel.MUSIC));
    actions.put(
        "menu.options.classic_mode_music",
        () -> preferences.toggle(AudioChannel.CLASSIC_MODE_MUSIC));
    for (DisplaySwitch part : DisplaySwitch.values()) {
      actions.put("menu.view." + part.getKey(), () -> preferences.toggle(part));
    }
    actions.put(
        "menu.options.announce_scenario",
        () ->
            preferences.change(
                options -> options.withAnnounceScenario(!options.announceScenario())));
    actions.put(
        "menu.view.smooth_scaling", () -> preferences.setSmoothScaling(!state.isSmoothScaling()));
    actions.put("menu.game.new", windows::newCity);
    actions.put("menu.game.quit", windows::exit);
    actions.put("menu.game.highscores", windows::highscores);
    actions.put("menu.game.settings", windows::settings);
    actions.put("menu.help.manual", windows::manual);
    actions.put("menu.help.updates", windows::checkForUpdates);
    actions.put("menu.help.report", windows::reportProblem);
    actions.put("menu.help.about", windows::about);
    actions.put("menu.help.secrets", windows::secrets);
    actions.put("menu.game.recent_cities_clear", recent::clear);
    actions.put("menu.view.chalk_overlay", state.getFlipChalk());
    actions.put("menu.view.budget", windows::budget);
    actions.putAll(state.getViewActions());
  }

  Runnable get(String key) {
    return checkNotNull(actions.get(key), "No action for %s", key);
  }
}
