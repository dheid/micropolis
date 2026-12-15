package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.text.MessageFormat;
import javax.swing.JTabbedPane;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class AboutPanelTest {

  private final AboutPanelFixture about = new AboutPanelFixture();

  @Test
  void showsVersionAndBuild() {
    assertThat(about.texts())
        .contains(
            MessageFormat.format(
                GuiStrings.STRINGS.getString("about.version"), "2.2.0", "69b9309"));
  }

  @Test
  void showsTheOperatingSystem() {
    assertThat(about.texts()).contains("Linux 6.1 (amd64)");
  }

  @Test
  void copyPutsVersionBuildJavaAndSystemOnTheClipboard() {
    about.click("about.copy");

    assertThat(about.getCopied())
        .containsExactly(
            "MicropolisJ 2.2.0 (build 69b9309)\nJava 25.0.1, Vendor\nLinux 6.1 (amd64)");
  }

  @Test
  void hasThreeTabs() {
    assertThat(about.components().filter(JTabbedPane.class::isInstance))
        .singleElement()
        .extracting(c -> ((JTabbedPane) c).getTabCount())
        .isEqualTo(3);
  }

  @Test
  void shipsTheLicenseText() {
    assertThat(about.texts()).contains("GNU GENERAL PUBLIC LICENSE");
  }

  @Test
  void creditsTheTrademarkAsTheNameLicenseAsks() {
    assertThat(about.texts()).contains("Micropolis GmbH");
  }

  @Test
  void closeButtonCloses() {
    about.click("about.close");

    assertThat(about.isClosed()).isTrue();
  }

  @Test
  void everyButtonHasAKeyboardMnemonic() {
    assertThat(about.buttons().filter(b -> !b.getText().isEmpty()))
        .filteredOn(b -> b.getClass().getName().startsWith("javax.swing.J"))
        .allMatch(b -> b.getMnemonic() != 0);
  }

  @Test
  void fitsOnTheSmallestSupportedScreen() {
    Dimension size = about.getPanel().getPreferredSize();

    assertThat(size.width <= 1280 && size.height <= 700).isTrue();
  }
}
