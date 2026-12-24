package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.compose.sound.PlayedInterfaceAudio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** How the main window gives the interface its sounds. */
class MainWindowSoundTest {
  private final FakeGameWindow window = new FakeGameWindow();

  // a minimized window stops the timers, so that the game does not run on after the test
  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void letsTheDialogsBeHeard() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() ->
        new MainWindow(
            window,
            new UserSettings(new FakePreferenceStore()),
            1,
            () -> new City(new Random(1)),
            status -> {}));

    assertThat(window.getDialogs().getAudio()).isInstanceOf(PlayedInterfaceAudio.class);
  }
}
