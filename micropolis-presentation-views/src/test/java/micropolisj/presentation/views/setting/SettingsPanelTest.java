package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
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
          /* undo= */ false);

  private final AtomicReference<GameOptions> accepted = new AtomicReference<>();
  private final AtomicReference<Boolean> cancelled = new AtomicReference<>(false);

  private SettingsPanel panel() {
    return new SettingsPanel(CUSTOM, accepted::set, () -> cancelled.set(true));
  }

  private static Stream<Component> components(Container root) {
    return Stream.of(root.getComponents())
        .flatMap(c ->
            c instanceof Container container
                ? Stream.concat(Stream.of(c), components(container))
                : Stream.of(c));
  }

  private static void click(SettingsPanel panel, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    components(panel)
        .filter(c -> c instanceof AbstractButton b && label.equals(b.getText()))
        .map(AbstractButton.class::cast)
        .findFirst()
        .orElseThrow()
        .doClick();
  }

  @Test
  void namesTheActionOnItsDefaultButton() {
    assertThat(panel().getSaveButton().getText())
        .isEqualTo(GuiStrings.STRINGS.getString("settings.save"));
  }

  @Test
  void saveHandsOverTheShownOptions() {
    click(panel(), "settings.save");

    assertThat(accepted.get()).isEqualTo(CUSTOM);
  }

  @Test
  void resetThenOkHandsOverTheDefaults() {
    SettingsPanel panel = panel();

    click(panel, "settings.reset");
    click(panel, "settings.save");

    assertThat(accepted.get()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void resetThenCancelChangesNothing() {
    SettingsPanel panel = panel();

    click(panel, "settings.reset");
    click(panel, "settings.cancel");

    assertThat(accepted.get()).isNull();
  }

  @Test
  void cancelCloses() {
    click(panel(), "settings.cancel");

    assertThat(cancelled.get()).isTrue();
  }

  @Test
  void everyButtonHasAKeyboardMnemonic() {
    assertThat(components(panel()).filter(AbstractButton.class::isInstance))
        .filteredOn(c -> !((AbstractButton) c).getText().isEmpty())
        .filteredOn(c -> c.getClass().getName().startsWith("javax.swing.J"))
        .isNotEmpty()
        .allMatch(c -> ((AbstractButton) c).getMnemonic() != 0);
  }

  @Test
  void lettingThePlayerSwitchPraiseOn() {
    SettingsPanel panel = panel();

    click(panel, "settings.praise");
    panel.getSaveButton().doClick();

    assertThat(accepted.get().praise()).isTrue();
  }
}
