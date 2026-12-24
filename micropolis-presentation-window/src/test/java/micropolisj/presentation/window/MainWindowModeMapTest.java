package micropolisj.presentation.window;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.menu.MenuCommand;
import micropolisj.presentation.client.menu.MenuEntry;
import micropolisj.presentation.client.menu.MenuGroup;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The small map of the main window when the mode of the city changes. */
class MainWindowModeMapTest {
  private final FakeGameWindow window = new FakeGameWindow();

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    UserSettings settings = new UserSettings(new FakePreferenceStore());
    EventQueue.invokeAndWait(
        () -> new MainWindow(window, settings, 1, () -> new City(new Random(1)), status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  private void choose(String key) throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(
        () -> choose(window.getParts().getMenu().menus(), STRINGS.getString(key)));
  }

  private static void choose(Collection<? extends MenuEntry> entries, String label) {
    for (MenuEntry entry : entries) {
      if (entry instanceof MenuCommand command && command.label().equals(label)) {
        command.action().run();
      } else if (entry instanceof MenuGroup group) {
        choose(group.entries(), label);
      }
    }
  }

  // the radio item of the View menu that is ticked tells which map the small map shows
  private boolean shows(MapState map) {
    return isTicked(
        window.getParts().getMenu().menus(), STRINGS.getString("menu.overlays." + map.name()));
  }

  private static boolean isTicked(Collection<? extends MenuEntry> entries, String label) {
    return entries.stream()
        .anyMatch(entry ->
            switch (entry) {
              case MenuCommand command -> command.label().equals(label) && command.selected();
              case MenuGroup group -> isTicked(group.entries(), label);
              default -> false;
            });
  }

  @Test
  void showsTheLandValueWhenTheCityTurnsClassicUnderTheMapOfChange()
      throws InterruptedException, InvocationTargetException {
    choose("menu.options.mode.modern");
    choose("menu.overlays.LANDVALUE_CHANGE_OVERLAY");

    choose("menu.options.mode.classic");

    assertThat(shows(MapState.LANDVALUE_OVERLAY)).isTrue();
  }

  @Test
  void showsTheMapOfChangeInTheModernMode() throws InterruptedException, InvocationTargetException {
    choose("menu.options.mode.modern");

    choose("menu.overlays.LANDVALUE_CHANGE_OVERLAY");

    assertThat(shows(MapState.LANDVALUE_CHANGE_OVERLAY)).isTrue();
  }
}
