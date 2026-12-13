package micropolisj.gui.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.AbstractButton;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.text.GuiStrings;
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

  @Test
  void playBecomesTheDefaultButtonOfTheDialog() {
    NewCityPanel panel =
        new NewCityPanel(
            true,
            GameLevel.MIN_LEVEL,
            () -> new Micropolis(new Random(1)),
            city -> {},
            () -> {},
            () -> {});
    JRootPane rootPane = new JRootPane();

    panel.makePlayTheDefaultButtonOf(rootPane);

    assertThat(rootPane.getDefaultButton()).isSameAs(panel.getPlayButton());
  }

  @Test
  void playingHandsOverTheMapWithLevelAndStartingFunds() {
    AtomicReference<Micropolis> played = new AtomicReference<>();
    NewCityPanel panel =
        new NewCityPanel(
            true,
            GameLevel.MIN_LEVEL,
            () -> new Micropolis(new Random(1)),
            played::set,
            () -> {},
            () -> {});
    find(panel, JRadioButton.class).get(1).doClick();

    panel.getPlayButton().doClick();

    assertThat(played.get()).isSameAs(panel.getEngine());
    assertThat(played.get().getOptions().gameLevel()).isEqualTo(GameLevel.MIN_LEVEL + 1);
    assertThat(played.get().getBudget().getTotalFunds())
        .isEqualTo(GameLevel.getStartingFunds(GameLevel.MIN_LEVEL + 1));
  }

  @Test
  void browsingMapsKeepsThemInOrder() {
    NewCityPanel panel =
        new NewCityPanel(
            true,
            GameLevel.MIN_LEVEL,
            () -> new Micropolis(new Random(1)),
            m -> {},
            () -> {},
            () -> {});
    Micropolis first = panel.getEngine();
    AbstractButton previous = button(panel, "welcome.previous_map");
    assertThat(previous.isEnabled()).isFalse();

    button(panel, "welcome.next_map").doClick();
    Micropolis second = panel.getEngine();
    assertThat(second).isNotSameAs(first);
    assertThat(previous.isEnabled()).isTrue();

    previous.doClick();
    assertThat(panel.getEngine()).isSameAs(first);
    assertThat(previous.isEnabled()).isFalse();
    previous.doClick(); // nothing before the first map

    button(panel, "welcome.next_map").doClick();
    assertThat(panel.getEngine()).isSameAs(second);
  }

  @Test
  void loadAndLeaveButtonsCallBack() {
    AtomicInteger loads = new AtomicInteger();
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel =
        new NewCityPanel(
            true,
            GameLevel.MIN_LEVEL,
            () -> new Micropolis(new Random(1)),
            m -> {},
            loads::incrementAndGet,
            leaves::incrementAndGet);

    button(panel, "welcome.load_city").doClick();
    button(panel, "welcome.cancel").doClick();

    assertThat(loads).hasValue(1);
    assertThat(leaves).hasValue(1);
  }

  @Test
  void withoutCancelOptionTheLeaveButtonQuits() {
    NewCityPanel panel =
        new NewCityPanel(
            false,
            GameLevel.MIN_LEVEL,
            () -> new Micropolis(new Random(1)),
            m -> {},
            () -> {},
            () -> {});
    assertThat(button(panel, "welcome.quit")).isNotNull();
  }

  @Test
  void preselectsTheGivenDifficulty() {
    AtomicReference<Micropolis> played = new AtomicReference<>();
    NewCityPanel panel =
        new NewCityPanel(
            true,
            GameLevel.MAX_LEVEL,
            () -> new Micropolis(new Random(1)),
            played::set,
            () -> {},
            () -> {});

    panel.getPlayButton().doClick();

    assertThat(played.get().getOptions().gameLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void showsAMapGeneratedIntoACityFromTheFactory() {
    Micropolis city = new Micropolis(new Random(1));

    NewCityPanel panel =
        new NewCityPanel(true, GameLevel.MIN_LEVEL, () -> city, m -> {}, () -> {}, () -> {});

    assertThat(panel.getEngine()).isSameAs(city);
  }
}
