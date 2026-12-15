package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

/** The setting that offers undo, an aid beyond the original game. */
class SettingsUndoTest {

  private final AtomicReference<GameOptions> accepted = new AtomicReference<>();

  private static Stream<Component> components(Container root) {
    return Arrays.stream(root.getComponents())
        .flatMap(c ->
            c instanceof Container container
                ? Stream.concat(Stream.of(c), components(container))
                : Stream.of(c));
  }

  @Test
  void lettingThePlayerSwitchUndoOn() {
    SettingsPanel panel = new SettingsPanel(GameOptions.defaults(), accepted::set, () -> {});
    String label = GuiStrings.STRINGS.getString("settings.undo");
    components(panel)
        .filter(c -> c instanceof AbstractButton b && label.equals(b.getText()))
        .map(AbstractButton.class::cast)
        .findFirst()
        .orElseThrow()
        .doClick();

    panel.getSaveButton().doClick();

    assertThat(accepted.get().undo()).isTrue();
  }
}
