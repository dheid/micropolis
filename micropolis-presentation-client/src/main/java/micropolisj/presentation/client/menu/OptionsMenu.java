package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.AudioChannel;

/**
 * The Options menu: how the game plays. The difficulty comes first, then what the city does on its
 * own, then the switches of the game and its input; what the game shows is in {@link ViewMenu}.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class OptionsMenu {
  static final String GOALS_KEY = "menu.options.goals";
  static final String PREVIEW_KEY = "menu.options.tool_preview";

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
    // the classic mode has neither goals nor previews, so it shows no trace of them
    if (state.getOptions().mode() == GameMode.MODERN) {
      entries.add(commands.plain(GOALS_KEY, actions.get(GOALS_KEY)));
      entries.add(commands.check(PREVIEW_KEY, state.isToolPreview(), actions.get(PREVIEW_KEY)));
    }
    entries.add(new MenuSeparator());
    entries.add(check("disasters", !state.getOptions().noDisasters()));
    entries.add(check("announce_scenario", state.isAnnouncesScenario()));
    entries.add(check("sound", isOn(AudioChannel.SOUND)));
    entries.add(check("music", isOn(AudioChannel.MUSIC)));
    // the same switches as in the settings, so that a silent classic city explains itself here too
    entries.add(
        check("classic_mode_music", isOn(AudioChannel.CLASSIC_MODE_MUSIC))
            .withEnabled(isOn(AudioChannel.MUSIC)));
    entries.add(check("pie_menu", state.isPieMenu()));
    return MenuCommands.group("menu.options", entries);
  }

  private boolean isOn(AudioChannel channel) {
    return state.getAudioOn().contains(channel);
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
