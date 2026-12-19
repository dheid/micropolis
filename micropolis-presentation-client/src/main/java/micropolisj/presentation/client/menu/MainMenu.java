package micropolisj.presentation.client.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CheckpointRestore;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.tool.ToolOutcome;

/**
 * The menu bar of the main window: its menus, ordered by the usual conventions of games
 * (docs/UI_GUIDELINES.md), with the state that {@link MenuState} holds. A front end draws {@link
 * #menus()} again when {@link #subscribe} calls back.
 */
public final class MainMenu {
  static final List<Disaster> DISASTERS =
      List.of(
          Disaster.MONSTER,
          Disaster.FIRE,
          Disaster.FLOOD,
          Disaster.MELTDOWN,
          Disaster.TORNADO,
          Disaster.EARTHQUAKE,
          Disaster.AIR_CRASH);

  private final MenuActions actions;
  private final Function<Disaster, CompletionStage<Boolean>> disasters;

  private final CityFiles files;
  private final AutosaveRestore autosaves;
  private final CheckpointRestore checkpoints;
  private final MapZoom zoom;
  private final ToolOutcome strokes;
  private final MenuState state;
  private final MenuCommands commands;

  @SuppressWarnings("PMD.ExcessiveParameterList") // the collaborators that the items call
  public MainMenu(
      GameActions game,
      SettingsActions preferences,
      CityFiles files,
      AutosaveRestore autosaves,
      CheckpointRestore checkpoints,
      RecentCities recent,
      MapZoom zoom,
      MenuWindows windows,
      ToolOutcome strokes,
      MenuState state,
      MenuCommands commands) {
    this.disasters = game::invoke;
    this.files = files;
    this.autosaves = autosaves;
    this.checkpoints = checkpoints;
    this.zoom = zoom;
    this.strokes = strokes;
    this.state = state;
    this.commands = commands;
    actions = new MenuActions(game, preferences, windows, recent, state);
  }

  /** The menus as they are now. */
  public List<MenuGroup> menus() {
    List<MenuGroup> menus = new ArrayList<>();
    menus.add(gameMenu());
    // undo is an aid beyond the original game, offered only if the player allows it
    if (state.isUndoOffered()) {
      menus.add(editMenu());
    }
    menus.add(new ViewMenu(commands, state, actions, zoom).build());
    menus.add(new OptionsMenu(commands, state, actions).build());
    menus.add(disastersMenu());
    menus.add(helpMenu());
    return menus;
  }

  /** Calls {@code listener} whenever {@link #menus()} would answer differently. */
  public Runnable subscribe(Runnable listener) {
    return state.subscribe(listener);
  }

  private MenuGroup gameMenu() {
    return MenuCommands.group(
        "menu.game",
        List.of(
            commands.asking(
                "menu.game.new",
                () ->
                    files
                        .mayDiscard()
                        .thenAccept(discard -> {
                          if (discard) {
                            actions.get("menu.game.new").run();
                          }
                        }),
                /* enabled= */ true),
            commands.asking("menu.game.load", files::load, /* enabled= */ true),
            commands.asking(
                "menu.game.samples", () -> files.getSamples().load(), /* enabled= */ true),
            commands.asking(
                "menu.game.scenarios", () -> files.getScenarios().load(), /* enabled= */ true),
            recentCitiesMenu(),
            new MenuSeparator(),
            commands.asking("menu.game.save", files::save, /* enabled= */ true),
            commands.asking("menu.game.save_as", files::saveAs, /* enabled= */ true),
            commands.asking(
                "menu.game.restore_autosave", autosaves::choose, state.isAutosavesAvailable()),
            commands.asking(
                "menu.game.restore_checkpoint",
                checkpoints::restore,
                state.isCheckpointAvailable()),
            new MenuSeparator(),
            commands.plain("menu.game.settings", actions.get("menu.game.settings")),
            new MenuSeparator(),
            commands.plain("menu.game.quit", actions.get("menu.game.quit"))));
  }

  private MenuGroup recentCitiesMenu() {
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

  private MenuGroup editMenu() {
    return MenuCommands.group(
        "menu.edit",
        List.of(
            commands.plain("menu.edit.undo", strokes::undo),
            commands.plain("menu.edit.redo", strokes::redo)));
  }

  private MenuGroup disastersMenu() {
    List<MenuEntry> entries = new ArrayList<>();
    for (Disaster disaster : DISASTERS) {
      entries.add(
          commands.asking(
              "menu.disasters." + disaster.name(),
              () -> disasters.apply(disaster),
              /* enabled= */ true));
    }
    return MenuCommands.group("menu.disasters", entries);
  }

  private MenuGroup helpMenu() {
    List<MenuEntry> entries = new ArrayList<>();
    entries.add(commands.plain("menu.help.manual", actions.get("menu.help.manual")));
    entries.add(commands.plain("menu.help.updates", actions.get("menu.help.updates")));
    entries.add(commands.plain("menu.help.report", actions.get("menu.help.report")));
    if (state.isSecretsOffered()) {
      entries.add(commands.plain("menu.help.secrets", actions.get("menu.help.secrets")));
    }
    entries.add(commands.plain("menu.help.about", actions.get("menu.help.about")));
    return MenuCommands.group("menu.help", entries);
  }
}
