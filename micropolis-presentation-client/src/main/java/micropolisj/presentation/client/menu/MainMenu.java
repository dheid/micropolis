package micropolisj.presentation.client.menu;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.game.GameActions;
import micropolisj.presentation.client.game.MenuWindows;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.persistence.AutosaveRestore;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.tool.ToolOutcome;

/**
 * The menu bar of the main window: its menus, in the order of the original game, with the state
 * that {@link MenuState} holds. A front end draws {@link #menus()} again when {@link #subscribe}
 * calls back.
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
      RecentCities recent,
      MapZoom zoom,
      MenuWindows windows,
      ToolOutcome strokes,
      MenuState state,
      ErrorReporter errors) {
    this.disasters = game::invoke;
    this.files = files;
    this.autosaves = autosaves;
    this.zoom = zoom;
    this.strokes = strokes;
    this.state = state;
    commands = new MenuCommands(errors);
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
    menus.add(optionsMenu());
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
            commands.asking("menu.game.save", files::save, /* enabled= */ true),
            commands.asking("menu.game.save_as", files::saveAs, /* enabled= */ true),
            commands.asking(
                "menu.game.restore_autosave", autosaves::choose, state.isAutosavesAvailable()),
            new MenuSeparator(),
            recentCitiesMenu(),
            commands.plain("menu.game.exit", actions.get("menu.game.exit"))));
  }

  private MenuGroup recentCitiesMenu() {
    List<MenuEntry> entries =
        new ArrayList<>(state.getRecentCities().stream().map(this::recentCity).toList());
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

  private MenuEntry recentCity(String path) {
    File file = new File(path);
    return commands.named(file.getName(), () -> files.openRecent(file));
  }

  private MenuGroup editMenu() {
    return MenuCommands.group(
        "menu.edit",
        List.of(
            commands.plain("menu.edit.undo", strokes::undo),
            commands.plain("menu.edit.redo", strokes::redo)));
  }

  private MenuGroup optionsMenu() {
    return MenuCommands.group(
        "menu.options",
        List.of(
            difficultyMenu(),
            commands.check(
                "menu.options.auto_budget",
                state.getOptions().autoBudget(),
                actions.get("menu.options.auto_budget")),
            commands.check(
                "menu.options.auto_bulldoze",
                state.getOptions().autoBulldoze(),
                actions.get("menu.options.auto_bulldoze")),
            commands.check(
                "menu.options.auto_goto",
                state.getOptions().autoGo(),
                actions.get("menu.options.auto_goto")),
            commands.check(
                "menu.options.disasters",
                !state.getOptions().noDisasters(),
                actions.get("menu.options.disasters")),
            commands.check(
                "menu.options.sound", state.isSoundOn(), actions.get("menu.options.sound")),
            commands.check(
                "menu.options.announce_scenario",
                state.isAnnouncesScenario(),
                actions.get("menu.options.announce_scenario")),
            commands.check(
                "menu.options.pie_menu", state.isPieMenu(), actions.get("menu.options.pie_menu")),
            commands.check(
                "menu.options.chalk_overlay",
                state.isChalkShown(),
                actions.get("menu.options.chalk_overlay")),
            new MenuSeparator(),
            commands.plain("menu.options.settings", actions.get("menu.options.settings")),
            commands.check(
                "menu.options.smooth_scaling",
                state.isSmoothScaling(),
                actions.get("menu.options.smooth_scaling")),
            commands.plain("menu.options.zoom_in", () -> zoom.step(1)),
            commands.plain("menu.options.zoom_out", () -> zoom.step(-1))));
  }

  private MenuGroup difficultyMenu() {
    List<MenuEntry> levels = new ArrayList<>();
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      int chosen = level;
      levels.add(
          commands.radio(
              "menu.difficulty." + level,
              state.getOptions().gameLevel() == level,
              actions.get("menu.difficulty." + chosen)));
    }
    return MenuCommands.group("menu.difficulty", levels);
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
    entries.add(commands.plain("menu.help.about", actions.get("menu.help.about")));
    if (state.isSecretsOffered()) {
      entries.add(commands.plain("menu.help.secrets", actions.get("menu.help.secrets")));
    }
    return MenuCommands.group("menu.help", entries);
  }
}
