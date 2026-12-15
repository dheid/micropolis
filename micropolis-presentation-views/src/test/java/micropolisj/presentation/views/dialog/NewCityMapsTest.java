package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.arrow;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.function.Consumer;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.newcity.NewMap;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Browsing the maps offered for a new city. */
class NewCityMapsTest {
  private static final String NEXT = "welcome.next_map";

  private static NewCityPanel panel(Consumer<City> onPlay) {
    return new NewCityPanel(
        /* showCancelOption= */ true,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), onPlay),
        new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
        address -> true);
  }

  @Test
  void thereIsNothingBeforeTheFirstMap() {
    NewCityPanel panel = panel(city -> {});

    assertThat(arrow(panel, "welcome.previous_map").isEnabled()).isFalse();
  }

  @Test
  void theNextMapIsAnotherOne() {
    NewCityPanel panel = panel(city -> {});
    NewMap first = panel.getShownMap();

    arrow(panel, NEXT).doClick();

    assertThat(panel.getShownMap()).isNotSameAs(first);
  }

  @Test
  void goingBackShowsTheFirstMapAgain() {
    NewCityPanel panel = panel(city -> {});
    NewMap first = panel.getShownMap();
    arrow(panel, NEXT).doClick();

    arrow(panel, "welcome.previous_map").doClick();

    assertThat(panel.getShownMap()).isSameAs(first);
  }

  @Test
  void goingForwardAgainShowsTheSameSecondMap() {
    NewCityPanel panel = panel(city -> {});
    arrow(panel, NEXT).doClick();
    NewMap second = panel.getShownMap();
    arrow(panel, "welcome.previous_map").doClick();

    arrow(panel, NEXT).doClick();

    assertThat(panel.getShownMap()).isSameAs(second);
  }

  @Test
  void showsAMapGeneratedIntoACityFromTheFactory() {
    City city = new City(new Random(1));

    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> city, played -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);

    assertThat(panel.getShownMap().map().tiles()).isSameAs(city.getCityMap());
  }
}
