package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import javax.swing.AbstractButton;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.WheelMode;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class SettingsPanelTest {

  private static final GameOptions CUSTOM =
      new GameOptions(
          /* sound= */ false,
          2,
          "de",
          24,
          InterpolationMode.NEAREST_NEIGHBOR,
          /* reducedMotion= */ true,
          0,
          /* autosave= */ false,
          /* pauseInBackground= */ false,
          InterfaceTheme.DARK,
          WheelMode.PAN,
          /* resumeLastCity= */ true,
          /* praise= */ false,
          /* explanations= */ false,
          /* undo= */ false,
          /* announceScenario= */ false);

  private final AtomicReference<GameOptions> accepted = new AtomicReference<>();
  private final AtomicReference<Boolean> cancelled = new AtomicReference<>(false);

  private SettingsPanel panel() {
    return new SettingsPanel(CUSTOM, accepted::set, () -> cancelled.set(true));
  }

  @Test
  void namesTheActionOnItsDefaultButton() {
    assertThat(panel().getSaveButton().getText())
        .isEqualTo(GuiStrings.STRINGS.getString("settings.save"));
  }

  @Test
  void saveHandsOverTheShownOptions() {
    PanelClicks.click(panel(), "settings.save");

    assertThat(accepted.get()).isEqualTo(CUSTOM);
  }

  @Test
  void resetThenOkHandsOverTheDefaults() {
    SettingsPanel panel = panel();

    PanelClicks.click(panel, "settings.reset");
    PanelClicks.click(panel, "settings.save");

    assertThat(accepted.get()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void resetThenCancelChangesNothing() {
    SettingsPanel panel = panel();

    PanelClicks.click(panel, "settings.reset");
    PanelClicks.click(panel, "settings.cancel");

    assertThat(accepted.get()).isNull();
  }

  @Test
  void cancelCloses() {
    PanelClicks.click(panel(), "settings.cancel");

    assertThat(cancelled.get()).isTrue();
  }

  @Test
  void everyButtonHasAKeyboardMnemonic() {
    assertThat(PanelClicks.components(panel()).filter(AbstractButton.class::isInstance))
        .filteredOn(c -> !((AbstractButton) c).getText().isEmpty())
        .filteredOn(c -> c.getClass().getName().startsWith("javax.swing.J"))
        .isNotEmpty()
        .allMatch(c -> ((AbstractButton) c).getMnemonic() != 0);
  }
}
