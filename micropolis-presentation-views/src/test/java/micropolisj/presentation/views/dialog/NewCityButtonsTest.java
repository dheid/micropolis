package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.button;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** The buttons of the {@link NewCityPanel} that leave it for something else. */
class NewCityButtonsTest {

  private static NewCityPanel panelWith(NewCityActions actions) {
    return new NewCityPanel(
        /* showCancelOption= */ true,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
        actions,
        address -> true);
  }

  @Test
  void theLoadButtonCallsBack() {
    AtomicInteger loads = new AtomicInteger();
    NewCityPanel panel =
        panelWith(
            new NewCityActions(loads::incrementAndGet, () -> {}, () -> {}, () -> {}, () -> {}));

    button(panel, "welcome.load_city").doClick();

    assertThat(loads).hasValue(1);
  }

  @Test
  void theCancelButtonLeaves() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel =
        panelWith(
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, leaves::incrementAndGet));

    button(panel, "welcome.cancel").doClick();

    assertThat(leaves).hasValue(1);
  }

  @Test
  void theSettingsButtonCallsBack() {
    AtomicInteger asked = new AtomicInteger();
    NewCityPanel panel =
        panelWith(
            new NewCityActions(() -> {}, () -> {}, () -> {}, asked::incrementAndGet, () -> {}));

    button(panel, "menu.options.settings").doClick();

    assertThat(asked).hasValue(1);
  }

  @Test
  void offersTheScenarios() {
    AtomicInteger asked = new AtomicInteger();
    NewCityPanel panel =
        panelWith(
            new NewCityActions(() -> {}, () -> {}, asked::incrementAndGet, () -> {}, () -> {}));

    button(panel, "welcome.scenarios").doClick();

    assertThat(asked).hasValue(1);
  }

  @Test
  void offersTheSampleCities() {
    AtomicInteger asked = new AtomicInteger();
    NewCityPanel panel =
        panelWith(
            new NewCityActions(() -> {}, asked::incrementAndGet, () -> {}, () -> {}, () -> {}));

    button(panel, "welcome.samples").doClick();

    assertThat(asked).hasValue(1);
  }
}
