package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsPanelAidsTest {

  private final AtomicReference<GameOptions> accepted = new AtomicReference<>();
  private final SettingsPanel panel =
      new SettingsPanel(
          GameOptions.defaults().withPraise(false).withExplanations(false),
          accepted::set,
          () -> {});

  @Test
  void lettingThePlayerSwitchPraiseOn() {
    PanelClicks.click(panel, "settings.praise");
    panel.getSaveButton().doClick();

    assertThat(accepted.get().praise()).isTrue();
  }

  @Test
  void lettingThePlayerSwitchExplanationsOn() {
    PanelClicks.click(panel, "settings.explanations");
    panel.getSaveButton().doClick();

    assertThat(accepted.get().explanations()).isTrue();
  }

  @Test
  void keepsPraiseOffWhenOnlyExplanationsAreSwitchedOn() {
    PanelClicks.click(panel, "settings.explanations");
    panel.getSaveButton().doClick();

    assertThat(accepted.get().praise()).isFalse();
  }
}
