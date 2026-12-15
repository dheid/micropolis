package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.net.URI;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.JTextArea;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The button of the {@link NewCityPanel} that opens the manual in the browser. */
class NewCityManualTest {
  private static final String MANUAL = "https://micropolis.daniel-heid.de/manual/";

  private final List<URI> opened = new ArrayList<>();
  private boolean browserWorks = true;
  private Locale system;

  @BeforeEach
  void speakEnglish() {
    system = Locale.getDefault();
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreLanguage() {
    Locale.setDefault(system);
  }

  private NewCityPanel panel() {
    return new NewCityPanel(
        /* showCancelOption= */ false,
        GameLevel.MIN_LEVEL,
        CityPanels.generatedMaps(() -> new City(new Random(1)), city -> {}),
        new NewCityActions(() -> {}, () -> {}, () -> {}, () -> {}, () -> {}),
        address -> {
          opened.add(address);
          return browserWorks;
        });
  }

  private static AbstractButton manualButton(NewCityPanel panel) {
    String label = GuiStrings.STRINGS.getString("welcome.manual");
    return find(panel, AbstractButton.class).stream()
        .filter(b -> b.getText().startsWith(label))
        .findFirst()
        .orElseThrow();
  }

  @Test
  void opensTheManualOnClick() {
    NewCityPanel panel = panel();

    manualButton(panel).doClick();

    assertThat(opened).containsExactly(URI.create(MANUAL));
  }

  @Test
  void opensTheManualInTheLanguageOfTheGame() {
    Locale.setDefault(Locale.GERMANY);
    NewCityPanel panel = panel();

    manualButton(panel).doClick();

    assertThat(opened).containsExactly(URI.create("https://micropolis.daniel-heid.de/de/manual/"));
  }

  @Test
  void opensNothingBeforeAClick() {
    panel();

    assertThat(opened).isEmpty();
  }

  @Test
  void showsTheAddressWhenNoBrowserStarts() {
    browserWorks = false;
    NewCityPanel panel = panel();

    manualButton(panel).doClick();

    assertThat(find(panel, JTextArea.class))
        .filteredOn(Component::isVisible)
        .extracting(JTextArea::getText)
        .anyMatch(text -> text.endsWith(MANUAL));
  }

  @Test
  void hidesTheAddressWhileTheBrowserStarts() {
    NewCityPanel panel = panel();

    manualButton(panel).doClick();

    assertThat(find(panel, JTextArea.class)).noneMatch(Component::isVisible);
  }

  @Test
  void namesThatItOpensTheBrowser() {
    String label = GuiStrings.STRINGS.getString("welcome.manual");

    assertThat(manualButton(panel()).getAccessibleContext().getAccessibleName())
        .isEqualTo(
            MessageFormat.format(GuiStrings.STRINGS.getString("about.opens_browser"), label));
  }
}
