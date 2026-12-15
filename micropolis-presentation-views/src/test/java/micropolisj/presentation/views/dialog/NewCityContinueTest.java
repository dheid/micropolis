package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JRootPane;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

/** The button that continues the city played last. */
class NewCityContinueTest {
  private static final String CITY = "town";

  private final AtomicInteger continued = new AtomicInteger();
  private final NewCityPanel panel =
      new NewCityPanel(
          /* showCancelOption= */ false,
          GameLevel.MIN_LEVEL,
          CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
          new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
          address -> true);
  private final JRootPane rootPane = new JRootPane();

  private void offer(boolean opens) {
    panel
        .getOpenColumn()
        .offerContinue(
            CITY,
            () -> {
              continued.incrementAndGet();
              return opens;
            });
    panel.getOpenColumn().makeDefaultButtonOf(rootPane);
  }

  private static String label() {
    return GuiStrings.STRINGS.getString("welcome.continue");
  }

  private List<String> labels() {
    return NewCityPanelTest.find(panel, JLabel.class).stream().map(JLabel::getText).toList();
  }

  @Test
  void namesTheCity() {
    offer(true);

    assertThat(labels()).contains(CITY);
  }

  @Test
  void describesTheCityToScreenReaders() {
    offer(true);

    assertThat(rootPane.getDefaultButton().getAccessibleContext().getAccessibleDescription())
        .isEqualTo(CITY);
  }

  @Test
  void isAbsentWithoutALastCity() {
    assertThat(NewCityPanelTest.find(panel, AbstractButton.class))
        .extracting(AbstractButton::getText)
        .doesNotContain(label());
  }

  @Test
  void removesTheWholeBlockIfTheCityCannotBeOpened() {
    offer(false);

    rootPane.getDefaultButton().doClick();

    assertThat(labels()).doesNotContain(CITY);
  }

  @Test
  void isTheDefaultButton() {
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
  void leavesFoundingAsDefaultIfTheCityCannotBeOpened() {
    offer(false);

    rootPane.getDefaultButton().doClick();

    assertThat(rootPane.getDefaultButton()).isSameAs(panel.getFoundButton());
  }
}
