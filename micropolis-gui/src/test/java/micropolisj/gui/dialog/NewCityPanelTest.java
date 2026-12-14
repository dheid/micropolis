package micropolisj.gui.dialog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class NewCityPanelTest {

  static <T extends Component> List<T> find(Container root, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (Component c : root.getComponents()) {
      if (type.isInstance(c)) {
        found.add(type.cast(c));
      }
      if (c instanceof Container container) {
        found.addAll(find(container, type));
      }
    }
    return found;
  }

  static AbstractButton button(NewCityPanel panel, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return find(panel, AbstractButton.class).stream()
        .filter(b -> label.equals(b.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static NewCityPanel panel(Consumer<Micropolis> onPlay) {
    return new NewCityPanel(
        /* showCancelOption= */ true,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new Micropolis(new Random(1)), onPlay),
        new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}));
  }

  @Test
  void playBecomesTheDefaultButtonOfTheDialog() {
    NewCityPanel panel = panel(city -> {});
    JRootPane rootPane = new JRootPane();

    panel.getFooter().makeDefaultButtonOf(rootPane);

    assertThat(rootPane.getDefaultButton()).isSameAs(panel.getPlayButton());
  }

  @Test
  void playingHandsOverTheShownMap() {
    AtomicReference<Micropolis> played = new AtomicReference<>();
    NewCityPanel panel = panel(played::set);

    panel.getPlayButton().doClick();

    assertThat(played.get().getCityMap()).isSameAs(panel.getShownMap().map().tiles());
  }

  @Test
  void playingAppliesLevelAndStartingFunds() {
    AtomicReference<Micropolis> played = new AtomicReference<>();
    NewCityPanel panel = panel(played::set);
    find(panel, JRadioButton.class).get(1).doClick();

    panel.getPlayButton().doClick();

    assertThat(List.of(played.get()))
        .extracting(
            city -> city.getSettings().getOptions().gameLevel(),
            city -> city.getBudget().getTotalFunds())
        .containsExactly(
            tuple(GameLevel.MIN_LEVEL + 1, GameLevel.getStartingFunds(GameLevel.MIN_LEVEL + 1)));
  }

  @Test
  void theLoadButtonCallsBack() {
    AtomicInteger loads = new AtomicInteger();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new Micropolis(new Random(1)), city -> {}),
            new NewCityActions(loads::incrementAndGet, () -> {}, () -> {}, () -> {}));

    button(panel, "welcome.load_city").doClick();

    assertThat(loads).hasValue(1);
  }

  @Test
  void theCancelButtonLeaves() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new Micropolis(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, leaves::incrementAndGet));

    button(panel, "welcome.cancel").doClick();

    assertThat(leaves).hasValue(1);
  }

  @Test
  void withoutCancelOptionTheLeaveButtonQuits() {
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ false,
            GameLevel.MIN_LEVEL,
            CityPanels.generatedMaps(() -> new Micropolis(new Random(1)), city -> {}),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}));
    assertThat(button(panel, "welcome.quit")).isNotNull();
  }

  @Test
  void preselectsTheGivenDifficulty() {
    AtomicReference<Micropolis> played = new AtomicReference<>();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MAX_LEVEL,
            CityPanels.generatedMaps(() -> new Micropolis(new Random(1)), played::set),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}));

    panel.getPlayButton().doClick();

    assertThat(played.get().getSettings().getOptions().gameLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }
}
