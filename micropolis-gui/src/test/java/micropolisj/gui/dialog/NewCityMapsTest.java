package micropolisj.gui.dialog;

import static micropolisj.gui.dialog.NewCityPanelTest.button;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.function.Consumer;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.GameLevel;
import org.junit.jupiter.api.Test;

/** Browsing the maps offered for a new city. */
class NewCityMapsTest {
  private static final String NEXT = "welcome.next_map";

  private static NewCityPanel panel(Consumer<Micropolis> onPlay) {
    return new NewCityPanel(
        /* showCancelOption= */ true,
        GameLevel.MIN_LEVEL,
        () -> new Micropolis(new Random(1)),
        onPlay,
        () -> {},
        () -> {},
        () -> {});
  }

  @Test
  void thereIsNothingBeforeTheFirstMap() {
    NewCityPanel panel = panel(city -> {});

    assertThat(button(panel, "welcome.previous_map").isEnabled()).isFalse();
  }

  @Test
  void theNextMapIsAnotherOne() {
    NewCityPanel panel = panel(city -> {});
    Micropolis first = panel.getEngine();

    button(panel, NEXT).doClick();

    assertThat(panel.getEngine()).isNotSameAs(first);
  }

  @Test
  void goingBackShowsTheFirstMapAgain() {
    NewCityPanel panel = panel(city -> {});
    Micropolis first = panel.getEngine();
    button(panel, NEXT).doClick();

    button(panel, "welcome.previous_map").doClick();

    assertThat(panel.getEngine()).isSameAs(first);
  }

  @Test
  void goingForwardAgainShowsTheSameSecondMap() {
    NewCityPanel panel = panel(city -> {});
    button(panel, NEXT).doClick();
    Micropolis second = panel.getEngine();
    button(panel, "welcome.previous_map").doClick();

    button(panel, NEXT).doClick();

    assertThat(panel.getEngine()).isSameAs(second);
  }

  @Test
  void showsAMapGeneratedIntoACityFromTheFactory() {
    Micropolis city = new Micropolis(new Random(1));

    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            () -> city,
            m -> {},
            () -> {},
            () -> {},
            () -> {});

    assertThat(panel.getEngine()).isSameAs(city);
  }
}
