package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** Button arrangement of the {@link NewCityPanel}. */
class NewCityFooterTest {

  private static NewCityPanel panel(
      boolean showCancelOption, Consumer<City> onPlay, Runnable onLeave) {
    return new NewCityPanel(
        showCancelOption,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), onPlay),
        new NewCityActions(() -> {}, () -> {}, () -> {}, onLeave));
  }

  private static void layOut(Container root) {
    root.doLayout();
    for (Component c : root.getComponents()) {
      if (c instanceof Container container) {
        layOut(container);
      }
    }
  }

  private static Rectangle bounds(NewCityPanel panel, Component c) {
    return SwingUtilities.convertRectangle(c.getParent(), c.getBounds(), panel);
  }

  /** Texts of the buttons in the bottom row, from left to right. */
  private static List<String> footer(NewCityPanel panel) {
    panel.setSize(panel.getPreferredSize());
    layOut(panel);
    List<JButton> buttons = NewCityPanelTest.find(panel, JButton.class);
    int bottom = buttons.stream().mapToInt(b -> bounds(panel, b).y).max().orElseThrow();
    return buttons.stream()
        .filter(b -> bounds(panel, b).y == bottom)
        .sorted(Comparator.comparingInt(b -> bounds(panel, b).x))
        .map(JButton::getText)
        .toList();
  }

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  @Test
  void atFirstStartQuitIsFarFromTheBottomRightCorner() {
    NewCityPanel panel = panel(/* showCancelOption= */ false, m -> {}, () -> {});

    assertThat(footer(panel))
        .containsExactly(
            text("welcome.quit"),
            text("welcome.play_this_map"),
            text("welcome.load_city"),
            text("welcome.samples"),
            text("welcome.scenarios"));
  }

  @Test
  void openedFromTheGameCancelIsTheLastButton() {
    NewCityPanel panel = panel(/* showCancelOption= */ true, m -> {}, () -> {});

    assertThat(footer(panel))
        .containsExactly(
            text("welcome.play_this_map"),
            text("welcome.load_city"),
            text("welcome.samples"),
            text("welcome.scenarios"),
            text("welcome.cancel"));
  }

  @Test
  void mapNavigationSitsBelowThePreview() {
    NewCityPanel panel = panel(/* showCancelOption= */ true, m -> {}, () -> {});
    panel.setSize(panel.getPreferredSize());
    layOut(panel);
    Rectangle map = bounds(panel, NewCityPanelTest.find(panel, OverlayMapView.class).get(0));

    Rectangle next = bounds(panel, (Component) NewCityPanelTest.button(panel, "welcome.next_map"));

    assertThat(next.y).isGreaterThanOrEqualTo(map.y + map.height);
  }

  @Test
  void offersTheScenarios() {
    AtomicInteger asked = new AtomicInteger();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, asked::incrementAndGet, () -> {}));

    NewCityPanelTest.button(panel, "welcome.scenarios").doClick();

    assertThat(asked).hasValue(1);
  }

  @Test
  void offersTheSampleCities() {
    AtomicInteger asked = new AtomicInteger();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, asked::incrementAndGet, () -> {}, () -> {}));

    NewCityPanelTest.button(panel, "welcome.samples").doClick();

    assertThat(asked).hasValue(1);
  }
}
