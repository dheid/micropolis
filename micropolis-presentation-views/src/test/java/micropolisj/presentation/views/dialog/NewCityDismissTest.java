package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** What Esc and the close button do in the {@link NewCityPanel}. */
class NewCityDismissTest {

  private static NewCityPanel panel(
      boolean showCancelOption, Consumer<City> onPlay, Runnable onLeave) {
    return new NewCityPanel(
        showCancelOption,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), onPlay),
        new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, onLeave),
        address -> true);
  }

  private static void pressEscape(NewCityPanel panel) {
    Object name =
        panel
            .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .get(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
    if (name != null) {
      panel.getActionMap().get(name).actionPerformed(new ActionEvent(panel, 0, "escape"));
    }
  }

  @Test
  void escapeAtFirstStartPlaysTheShownMap() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel = panel(/* showCancelOption= */ false, played::set, () -> {});

    pressEscape(panel);

    assertThat(played.get().getCityMap()).isSameAs(panel.getShownMap().map().tiles());
  }

  @Test
  void escapeAtFirstStartNeverQuits() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel = panel(/* showCancelOption= */ false, m -> {}, leaves::incrementAndGet);

    pressEscape(panel);

    assertThat(leaves).hasValue(0);
  }

  @Test
  void escapeCancelsWhenOpenedFromTheGame() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel = panel(/* showCancelOption= */ true, m -> {}, leaves::incrementAndGet);

    pressEscape(panel);

    assertThat(leaves).hasValue(1);
  }

  @Test
  void closingAtFirstStartNeverQuits() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel = panel(/* showCancelOption= */ false, m -> {}, leaves::incrementAndGet);

    panel.close();

    assertThat(leaves).hasValue(0);
  }

  @Test
  void closingAtFirstStartPlaysTheShownMap() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel = panel(/* showCancelOption= */ false, played::set, () -> {});

    panel.close();

    assertThat(played.get().getCityMap()).isSameAs(panel.getShownMap().map().tiles());
  }

  @Test
  void closingCancelsWhenOpenedFromTheGame() {
    AtomicInteger leaves = new AtomicInteger();
    NewCityPanel panel = panel(/* showCancelOption= */ true, m -> {}, leaves::incrementAndGet);

    panel.close();

    assertThat(leaves).hasValue(1);
  }
}
