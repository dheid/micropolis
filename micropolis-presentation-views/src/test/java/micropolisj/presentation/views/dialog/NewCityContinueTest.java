package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.text.MessageFormat;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.AbstractButton;
import javax.swing.JRootPane;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** The button that continues the city played last. */
class NewCityContinueTest {
  private final AtomicInteger continued = new AtomicInteger();
  private final NewCityPanel panel =
      new NewCityPanel(
          /* showCancelOption= */ false,
          GameLevel.MIN_LEVEL,
          CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
          new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}));
  private final JRootPane rootPane = new JRootPane();

  private void offer(boolean opens) {
    panel
        .getFooter()
        .offerContinue(
            "town",
            () -> {
              continued.incrementAndGet();
              return opens;
            });
    panel.getFooter().makeDefaultButtonOf(rootPane);
  }

  private static String label() {
    return MessageFormat.format(GuiStrings.STRINGS.getString("welcome.continue"), "town");
  }

  @Test
  void isTheDefaultButtonAndNamesTheCity() {
    offer(true);

    assertThat(rootPane.getDefaultButton().getText()).isEqualTo(label());
  }

  @Test
  void continuesTheCity() {
    offer(true);

    rootPane.getDefaultButton().doClick();

    assertThat(continued).hasValue(1);
  }

  @Test
  void disappearsIfTheCityCannotBeOpened() {
    offer(false);

    rootPane.getDefaultButton().doClick();

    assertThat(NewCityPanelTest.find(panel, AbstractButton.class))
        .extracting(AbstractButton::getText)
        .doesNotContain(label());
  }

  @Test
  void leavesPlayAsDefaultIfTheCityCannotBeOpened() {
    offer(false);

    rootPane.getDefaultButton().doClick();

    assertThat(rootPane.getDefaultButton()).isSameAs(panel.getPlayButton());
  }
}
