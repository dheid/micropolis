package micropolisj.presentation.window;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.map.MapInput;
import micropolisj.presentation.client.map.PointerAt;
import micropolisj.presentation.client.map.PointerButton;
import micropolisj.presentation.client.pie.PieMenu;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** A click with a building in the window, while the player wants to see its effect first. */
class MainWindowPreviewTest {
  private static final int FUNDS = 10_000;
  private static final int AT = 100;

  /** The entries of the pie menu that lead to the police station. */
  private static final int ZONES = 2;

  private static final int POLICE = 1;

  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final City city = new City(new Random(1));

  private void clickWithAPoliceStation(GameMode mode)
      throws InterruptedException, InvocationTargetException {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      for (int y = 0; y < city.getCityMap().getHeight(); y++) {
        city.getCityMap().setTile(x, y, (char) 0);
      }
    }
    city.getSettings().setMode(mode);
    city.getBudget().setTotalFunds(FUNDS);
    settings.setOptions(settings.getOptions().withToolPreview(true));
    EventQueue.invokeAndWait(() -> new MainWindow(window, settings, 1, () -> city, status -> {}));
    EventQueue.invokeAndWait(() -> {
      MapInput input = checkNotNull(window.getParts().getMap().getState().getInput());
      choosePoliceStation(input.pie());
      PointerAt place = new PointerAt(AT, AT, /* control= */ false);
      input.pointer().press(PointerButton.PRIMARY, place);
      input.pointer().release(PointerButton.PRIMARY, place);
    });
  }

  private static void choosePoliceStation(PieMenu pie) {
    pie.press(AT, AT);
    pie.choose(ZONES, AT, AT);
    pie.choose(POLICE, AT, AT);
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void costsNothingInTheModernMode() throws InterruptedException, InvocationTargetException {
    clickWithAPoliceStation(GameMode.MODERN);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(FUNDS);
  }

  @Test
  void buildsAtOnceInTheClassicMode() throws InterruptedException, InvocationTargetException {
    clickWithAPoliceStation(GameMode.CLASSIC);

    assertThat(city.getBudget().getTotalFunds()).isLessThan(FUNDS);
  }
}
