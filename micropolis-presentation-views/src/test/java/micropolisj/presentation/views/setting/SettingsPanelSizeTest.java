package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.subsystem.platform.InterfaceLook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The settings fit a small screen in the language with the longest texts. */
class SettingsPanelSizeTest {

  private Locale previous;

  @BeforeEach
  void enlargeTheFrenchInterface() {
    previous = Locale.getDefault();
    Locale.setDefault(Locale.FRENCH);
    // the most that the look and feel adds on Windows and Linux (175 %)
    InterfaceLook.zoom(1.75f);
  }

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
    Locale.setDefault(previous);
  }

  @Test
  void fitsASmallScreen() {
    SettingsPanel panel = new SettingsPanel(GameOptions.defaults(), options -> {}, () -> {});

    // 1280 x 800 less the title bar
    assertThat(panel.getPreferredSize())
        .matches(size -> size.width <= 1280 && size.height <= 760, "fits 1280 x 760");
  }
}
