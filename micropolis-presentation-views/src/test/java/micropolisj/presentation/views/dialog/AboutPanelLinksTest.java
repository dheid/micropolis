package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.text.MessageFormat;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class AboutPanelLinksTest {

  private final AboutPanelFixture about = new AboutPanelFixture();

  @Test
  void opensTheSourceCodeOnClick() {
    about.click("about.link.source");

    assertThat(about.getOpened())
        .containsExactly(URI.create("https://github.com/dheid/micropolis"));
  }

  @Test
  void opensNothingBeforeAClick() {
    assertThat(about.getOpened()).isEmpty();
  }

  @Test
  void showsTheAddressWhenNoBrowserStarts() {
    about.setBrowserWorks(false);

    about.click("about.link.issues");

    assertThat(about.texts()).contains("https://github.com/dheid/micropolis/issues/new/choose");
  }

  @Test
  void everyLinkNamesThatItOpensTheBrowser() {
    assertThat(about.buttons().filter(b -> b.getText().endsWith("↗")))
        .hasSize(4)
        .allMatch(b ->
            b.getAccessibleContext()
                .getAccessibleName()
                .equals(
                    MessageFormat.format(
                        GuiStrings.STRINGS.getString("about.opens_browser"),
                        b.getText().replace(" ↗", ""))));
  }
}
