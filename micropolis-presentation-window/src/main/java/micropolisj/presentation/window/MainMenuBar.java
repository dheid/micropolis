package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.io.File;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.views.input.MenuKeys;
import micropolisj.subsystem.render.InterpolationMode;

/** The menu bar of the main window. */
final class MainMenuBar extends JMenuBar {

  private static final long serialVersionUID = 1L;

  private final transient GameActions game;
  private final transient SettingsActions preferences;
  private final transient CityFiles files;
  private final transient RecentCities recent;
  private final transient MenuItems items;
  private final JMenu recentCities = new JMenu(STRINGS.getString("menu.game.recent_cities"));
  private final Map<Integer, JMenuItem> difficulties = new HashMap<>();
  private final Map<Speed, JMenuItem> speeds = new EnumMap<>(Speed.class);
  private JMenuItem autoBudget;
  private JMenuItem autoBulldoze;
  private JMenuItem autoGoto;
  private JMenuItem disasters;
  private JMenuItem sound;
  private JMenuItem smoothScaling;
  private final JMenuItem secrets;
  private final JMenu edit = MenuItems.menu("menu.edit");

  MainMenuBar(
      GameActions game,
      SettingsActions preferences,
      CityFiles files,
      AutosaveRestore autosaves,
      RecentCities recent,
      ZoomController zoom,
      MenuWindows windows,
      ToolOutcome strokes,
      MenuItems items) {
    this.game = game;
    this.preferences = preferences;
    this.files = files;
    this.recent = recent;
    this.items = items;
    addGameMenu(windows, autosaves);
    // undo is an aid beyond the original game, offered only if the player allows it
    items.add(edit, "menu.edit.undo", strokes::undo);
    items.add(edit, "menu.edit.redo", strokes::redo);
    add(edit);
    addOptionsMenu(zoom, windows);
    addDisastersMenu();
    addSpeedMenu();
    addWindowsMenu(windows);
    JMenu help = MenuItems.menu("menu.help");
    items.add(help, "menu.help.about", windows::about);
    secrets = items.add(help, "menu.help.secrets", windows::secrets);
    secrets.setVisible(false);
    add(help);
  }

  /** Offers the list of secrets only once there is one to show. */
  void setSecretsVisible(boolean anyFound) {
    secrets.setVisible(anyFound);
  }

  /** Ticks the items that describe the given state, and offers undo if the player allows it. */
  void showOptions(
      CityOptions options, boolean soundOn, InterpolationMode interpolation, boolean undo) {
    edit.setVisible(undo);
    for (int i = 0; i < edit.getItemCount(); i++) {
      edit.getItem(i).setEnabled(undo);
    }
    autoBudget.setSelected(options.autoBudget());
    autoBulldoze.setSelected(options.autoBulldoze());
    autoGoto.setSelected(options.autoGo());
    disasters.setSelected(!options.noDisasters());
    sound.setSelected(soundOn);
    smoothScaling.setSelected(interpolation == InterpolationMode.BILINEAR);
    speeds.forEach((speed, item) -> item.setSelected(options.simSpeed() == speed));
    difficulties.forEach((level, item) -> item.setSelected(options.gameLevel() == level));
  }

  void showRecentCities(List<String> paths) {
    recentCities.removeAll();
    if (paths.isEmpty()) {
      JMenuItem none = new JMenuItem(STRINGS.getString("menu.game.recent_cities_none"));
      none.setEnabled(false);
      recentCities.add(none);
      return;
    }
    paths.forEach(this::addRecentCity);
    recentCities.addSeparator();
    JMenuItem clear = new JMenuItem(STRINGS.getString("menu.game.recent_cities_clear"));
    items.onClick(clear, recent::clear);
    recentCities.add(clear);
  }

  private void addRecentCity(String path) {
    File file = new File(path);
    JMenuItem item = new JMenuItem(file.getName());
    item.setToolTipText(path);
    items.onClick(item, () -> files.openRecent(file));
    recentCities.add(item);
  }

  private void addGameMenu(MenuWindows windows, AutosaveRestore autosaves) {
    JMenu menu = MenuItems.menu("menu.game");
    items.add(
        menu,
        "menu.game.new",
        () -> {
          if (files.mayDiscard()) {
            windows.newCity();
          }
        });
    items.add(menu, "menu.game.load", files::load);
    items.add(menu, "menu.game.samples", () -> files.getSamples().load());
    items.add(menu, "menu.game.scenarios", () -> files.getScenarios().load());
    items.add(menu, "menu.game.save", files::save);
    items.add(menu, "menu.game.save_as", files::saveAs);
    JMenuItem restore = items.add(menu, "menu.game.restore_autosave", autosaves::choose);
    menu.addMenuListener(
        new MenuListener() {
          @Override
          public void menuSelected(MenuEvent e) {
            restore.setEnabled(autosaves.isPossible());
          }

          @Override
          public void menuDeselected(MenuEvent e) {
            // nothing to undo
          }

          @Override
          public void menuCanceled(MenuEvent e) {
            // nothing to undo
          }
        });
    menu.addSeparator();
    MenuKeys.apply(recentCities, "menu.game.recent_cities");
    menu.add(recentCities);
    items.add(menu, "menu.game.exit", windows::exit);
    add(menu);
  }

  private void addOptionsMenu(ZoomController zoom, MenuWindows windows) {
    JMenu menu = MenuItems.menu("menu.options");
    JMenu levels = MenuItems.menu("menu.difficulty");
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      difficulties.put(level, difficultyItem(levels, level));
    }
    menu.add(levels);
    autoBudget =
        items.addItem(
            menu, new JCheckBoxMenuItem(), "menu.options.auto_budget", game::toggleAutoBudget);
    autoBulldoze =
        items.addItem(
            menu, new JCheckBoxMenuItem(), "menu.options.auto_bulldoze", game::toggleAutoBulldoze);
    autoGoto =
        items.addItem(menu, new JCheckBoxMenuItem(), "menu.options.auto_goto", game::toggleAutoGo);
    disasters =
        items.addItem(
            menu, new JCheckBoxMenuItem(), "menu.options.disasters", game::toggleDisasters);
    sound =
        items.addItem(
            menu, new JCheckBoxMenuItem(), "menu.options.sound", preferences::toggleSound);
    menu.addSeparator();
    items.add(menu, "menu.options.settings", windows::settings);
    smoothScaling = new JCheckBoxMenuItem();
    items.addItem(
        menu,
        smoothScaling,
        "menu.options.smooth_scaling",
        () -> preferences.setSmoothScaling(smoothScaling.isSelected()));
    items.add(menu, "menu.options.zoom_in", () -> zoom.step(1));
    items.add(menu, "menu.options.zoom_out", () -> zoom.step(-1));
    add(menu);
  }

  private JMenuItem difficultyItem(JMenu menu, int level) {
    return items.addItem(
        menu,
        new JRadioButtonMenuItem(),
        "menu.difficulty." + level,
        () -> game.setDifficulty(level));
  }

  private JMenuItem speedItem(JMenu menu, Speed speed) {
    return items.addItem(
        menu,
        new JRadioButtonMenuItem(),
        "menu.speed." + speed.name(),
        () -> game.chooseSpeed(speed));
  }

  private void addDisastersMenu() {
    JMenu menu = MenuItems.menu("menu.disasters");
    for (Disaster disaster :
        List.of(
            Disaster.MONSTER,
            Disaster.FIRE,
            Disaster.FLOOD,
            Disaster.MELTDOWN,
            Disaster.TORNADO,
            Disaster.EARTHQUAKE,
            Disaster.AIR_CRASH)) {
      items.add(menu, "menu.disasters." + disaster.name(), () -> game.invoke(disaster));
    }
    add(menu);
  }

  private void addSpeedMenu() {
    JMenu menu = MenuItems.menu("menu.speed");
    for (Speed speed :
        List.of(
            Speed.SUPER_FAST,
            Speed.FAST,
            Speed.NORMAL,
            Speed.SLOW,
            Speed.SUPER_SLOW,
            Speed.PAUSED)) {
      speeds.put(speed, speedItem(menu, speed));
    }
    add(menu);
  }

  private void addWindowsMenu(MenuWindows windows) {
    JMenu menu = MenuItems.menu("menu.windows");
    items.add(menu, "menu.windows.budget", () -> game.viewBudget(windows::budget));
    items.add(menu, "menu.windows.evaluation", windows::evaluation);
    items.add(menu, "menu.windows.graph", windows::graphs);
    add(menu);
  }
}
