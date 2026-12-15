package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.AutosaveFixture;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The cities the game menu offers to open again. */
class MainMenuCitiesTest {
  private static final String GAME = "menu.game";

  private final MenuBarFixture fixture = new MenuBarFixture();

  private JMenuItem openGameMenuItem(String key) {
    JMenuItem item = fixture.item(GAME, key);
    JMenu menu = (JMenu) ((JPopupMenu) item.getParent()).getInvoker();
    MenuEvent selection = new MenuEvent(menu);
    for (MenuListener listener : menu.getMenuListeners()) {
      listener.menuSelected(selection);
    }
    return item;
  }

  @Test
  void disablesRestoringWithoutAnAutosave(@TempDir Path dir) {
    fixture.getGame().setAutosaveDirectory(dir);

    assertThat(openGameMenuItem("menu.game.restore_autosave").isEnabled()).isFalse();
  }

  @Test
  void offersRestoringAnAutosave(@TempDir Path dir) throws IOException {
    fixture.getGame().setAutosaveDirectory(dir);
    AutosaveFixture.writeAutosave(dir, fixture.getGame().city().getStorage().toBytes());

    assertThat(openGameMenuItem("menu.game.restore_autosave").isEnabled()).isTrue();
  }

  @Test
  void opensTheChosenSampleCity() {
    fixture.getGame().getPrompts().setSampleToOpen(Optional.of(SampleCity.SENRI));
    City before = fixture.getGame().city();

    fixture.item(GAME, "menu.game.samples").doClick();

    assertThat(fixture.getGame().city()).isNotSameAs(before);
  }

  @Test
  void listsNoRecentCitiesAsADisabledEntry() {
    fixture.getBar().showRecentCities(List.of());

    assertThat(((JMenu) fixture.item(GAME, "menu.game.recent_cities")).getItem(0).isEnabled())
        .isFalse();
  }

  @Test
  void listsRecentCitiesByFileName() {
    fixture.getBar().showRecentCities(List.of("/tmp/a.cty"));

    assertThat(((JMenu) fixture.item(GAME, "menu.game.recent_cities")).getItem(0).getText())
        .isEqualTo("a.cty");
  }
}
