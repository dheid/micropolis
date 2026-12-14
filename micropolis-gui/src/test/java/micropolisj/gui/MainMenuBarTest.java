package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.persistence.AutosaveFixture;
import micropolisj.gui.prompt.ErrorReporter;
import micropolisj.gui.render.InterpolationMode;
import micropolisj.gui.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@SuppressWarnings("PMD.TooManyMethods") // one method per behavior
class MainMenuBarTest implements MenuWindows {
  private static final String GAME = "menu.game";
  private static final String OPTIONS = "menu.options";
  private static final String WINDOWS = "menu.windows";
  private static final String SPEED = "menu.speed";

  private final GameFixture game = new GameFixture();
  private final List<String> opened = new ArrayList<>();
  private final MainMenuBar bar =
      new MainMenuBar(
          game.getActions(),
          game.getPreferences(),
          game.getFiles(),
          game.getRestore(),
          game.getRecent(),
          game.getZoom(),
          this,
          new ErrorReporter(game.getPrompts(), () -> {}));

  @Override
  public void newCity() {
    opened.add("new");
  }

  @Override
  public void settings() {
    opened.add("settings");
  }

  @Override
  public void budget() {
    opened.add("budget");
  }

  @Override
  public void evaluation() {
    opened.add("evaluation");
  }

  @Override
  public void graphs() {
    opened.add("graphs");
  }

  @Override
  public void about() {
    opened.add("about");
  }

  @Override
  public void exit() {
    opened.add("exit");
  }

  private JMenuItem item(String menuKey, String itemKey) {
    String menuLabel = GuiStrings.STRINGS.getString(menuKey);
    String itemLabel = GuiStrings.STRINGS.getString(itemKey);
    for (int m = 0; m < bar.getMenuCount(); m++) {
      JMenu menu = bar.getMenu(m);
      for (int i = 0; menu.getText().equals(menuLabel) && i < menu.getItemCount(); i++) {
        JMenuItem item = menu.getItem(i);
        if (item != null && item.getText().equals(itemLabel)) {
          return item;
        }
      }
    }
    throw new AssertionError(itemKey);
  }

  @Test
  void asksForANewCityWhenNothingIsLost() {
    item(GAME, "menu.game.new").doClick();

    assertThat(opened).containsExactly("new");
  }

  @Test
  void keepsTheCityWhenThePlayerCancelsForANewOne() {
    game.getChanges().playerActed();
    item(GAME, "menu.game.new").doClick();

    assertThat(opened).isEmpty();
  }

  private JMenuItem openGameMenuItem(String key) {
    JMenuItem item = item(GAME, key);
    JMenu menu = (JMenu) ((JPopupMenu) item.getParent()).getInvoker();
    MenuEvent selection = new MenuEvent(menu);
    for (MenuListener listener : menu.getMenuListeners()) {
      listener.menuSelected(selection);
    }
    return item;
  }

  @Test
  void disablesRestoringWithoutAnAutosave(@TempDir Path dir) {
    game.setAutosaveDirectory(dir);

    assertThat(openGameMenuItem("menu.game.restore_autosave").isEnabled()).isFalse();
  }

  @Test
  void offersRestoringAnAutosave(@TempDir Path dir) throws IOException {
    game.setAutosaveDirectory(dir);
    AutosaveFixture.writeAutosave(dir, game.getCity().toBytes());

    assertThat(openGameMenuItem("menu.game.restore_autosave").isEnabled()).isTrue();
  }

  @Test
  void selectsTheSuperSlowSpeed() {
    item(SPEED, "menu.speed.SUPER_SLOW").doClick();

    assertThat(game.getCity().getOptions().simSpeed()).isEqualTo(Speed.SUPER_SLOW);
  }

  @ParameterizedTest
  @CsvSource({
    "menu.game, menu.game.save_as, ctrl shift S",
    "menu.game, menu.game.exit, ctrl Q",
    "menu.options, menu.options.settings, ctrl COMMA",
    "menu.speed, menu.speed.PAUSED, P"
  })
  void hasTheStandardShortcut(String menu, String entry, String keys) {
    assertThat(item(menu, entry).getAccelerator()).isEqualTo(KeyStroke.getKeyStroke(keys));
  }

  @Test
  void pausesTheGame() {
    item(SPEED, "menu.speed.PAUSED").doClick();

    assertThat(game.getCity().getOptions().simSpeed()).isEqualTo(Speed.PAUSED);
  }

  @Test
  void resumesAtTheSpeedFromBeforeThePause() {
    item(SPEED, "menu.speed.FAST").doClick();
    item(SPEED, "menu.speed.PAUSED").doClick();
    item(SPEED, "menu.speed.PAUSED").doClick();

    assertThat(game.getCity().getOptions().simSpeed()).isEqualTo(Speed.FAST);
  }

  @Test
  void opensTheBudgetWindow() {
    item(WINDOWS, "menu.windows.budget").doClick();

    assertThat(opened).containsExactly("budget");
  }

  @Test
  void ticksTheOptionsOfTheCity() {
    bar.showOptions(game.getCity(), true, InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(item(OPTIONS, "menu.options.auto_budget").isSelected())
        .isEqualTo(game.getCity().getOptions().autoBudget());
  }

  @Test
  void listsNoRecentCitiesAsADisabledEntry() {
    bar.showRecentCities(List.of());

    assertThat(((JMenu) item(GAME, "menu.game.recent_cities")).getItem(0).isEnabled()).isFalse();
  }

  @Test
  void listsRecentCitiesByFileName() {
    bar.showRecentCities(List.of("/tmp/a.cty"));

    assertThat(((JMenu) item(GAME, "menu.game.recent_cities")).getItem(0).getText())
        .isEqualTo("a.cty");
  }
}
