package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The main window has the hints listen to the city it starts with. */
class MainWindowHintTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void explainsWhatHappensInItsFirstCity() throws InterruptedException, InvocationTargetException {
    City city = HintCity.withDarkHomes();

    EventQueue.invokeAndWait(() -> {
      new MainWindow(window, settings, 1, () -> city, status -> {});
      HintCity.run(city);
    });

    assertThat(settings.getSeenHints()).contains("UNPOWERED_ZONE");
  }
}
