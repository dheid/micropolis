package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The main window hands the prices of the played city to the pie menu of the map. */
class MainWindowPriceTest {
  private static final Tuning DEAR_ROADS = new Tuning(Map.of(Tunable.ROAD_COST, 1500));

  private final FakeGameWindow window = new FakeGameWindow();
  private final City city = new City(new Random(1));

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    city.getSettings().setMode(GameMode.MODERN);
    EventQueue.invokeAndWait(() ->
        new MainWindow(
            window, new UserSettings(new FakePreferenceStore()), 1, () -> city, status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void aChangedPriceReachesTheMapAtOnce() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> city.getSettings().setTuning(DEAR_ROADS));

    assertThat(window.getParts().getMap().getState().getTuning()).isEqualTo(DEAR_ROADS);
  }
}
