package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.ScreenArea;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the main window wires the game to the window it runs in. */
class MainWindowTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(
        () -> new MainWindow(window, settings, 1, () -> new City(new Random(1)), status -> {}));
  }

  // a minimized window stops the timers, so that the game does not run on after the test
  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  private void close() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(window::requestClose);
  }

  @Test
  void opensMaximizedOnTheFirstStart() {
    assertThat(window.getArea().isMaximized()).isTrue();
  }

  @Test
  void opensAtTheFirstSizeWithoutAScreen() {
    assertThat(window.getArea().bounds()).isEqualTo(new ScreenArea(0, 0, 1280, 800));
  }

  @Test
  void showsTheNewCityInTheTitle() {
    assertThat(window.getTitles()).last().isEqualTo(CityFileNames.caption(Optional.empty()));
  }

  @Test
  void closesTheWindowWhenNothingIsUnsaved()
      throws InterruptedException, InvocationTargetException {
    close();

    assertThat(window.isClosed()).isTrue();
  }

  @Test
  void remembersThePlacementWhenClosing() throws InterruptedException, InvocationTargetException {
    close();

    assertThat(settings.getWindowBounds()).isNotNull();
  }
}
