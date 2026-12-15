package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.text.GuiStrings;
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

  static AbstractButton arrow(NewCityPanel panel, String key) {
    String name = GuiStrings.STRINGS.getString(key);
    return find(panel, AbstractButton.class).stream()
        .filter(b -> name.equals(b.getAccessibleContext().getAccessibleName()))
        .findFirst()
        .orElseThrow();
  }

  private static NewCityPanel panel(Consumer<City> onPlay) {
    return new NewCityPanel(
        /* showCancelOption= */ true,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), onPlay),
        new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
        address -> true);
  }

  @Test
  void foundingBecomesTheDefaultButtonOfTheDialog() {
    NewCityPanel panel = panel(city -> {});
    JRootPane rootPane = new JRootPane();

    panel.getOpenColumn().makeDefaultButtonOf(rootPane);

    assertThat(rootPane.getDefaultButton()).isSameAs(panel.getFoundButton());
  }

  @Test
  void playingHandsOverTheShownMap() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel = panel(played::set);

    panel.getFoundButton().doClick();

    assertThat(played.get().getCityMap()).isSameAs(panel.getShownMap().map().tiles());
  }

  @Test
  void playingAppliesLevelAndStartingFunds() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel = panel(played::set);
    find(panel, JRadioButton.class).get(1).doClick();

    panel.getFoundButton().doClick();

    assertThat(List.of(played.get()))
        .extracting(
            city -> city.getSettings().getOptions().gameLevel(),
            city -> city.getBudget().getTotalFunds())
        .containsExactly(
            tuple(GameLevel.MIN_LEVEL + 1, GameLevel.getStartingFunds(GameLevel.MIN_LEVEL + 1)));
  }

  @Test
  void foundsWithTheDifficultyShownLater() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel = panel(played::set);
    panel.showDifficulty(GameLevel.MAX_LEVEL);

    panel.getFoundButton().doClick();

    assertThat(played.get().getSettings().getOptions().gameLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void preselectsTheGivenDifficulty() {
    AtomicReference<City> played = new AtomicReference<>();
    NewCityPanel panel =
        new NewCityPanel(
            /* showCancelOption= */ true,
            GameLevel.MAX_LEVEL,
            CityPanels.generatedMaps(() -> new City(new Random(1)), played::set),
            new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
            address -> true);

    panel.getFoundButton().doClick();

    assertThat(played.get().getSettings().getOptions().gameLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }
}
