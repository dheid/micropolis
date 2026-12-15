package micropolisj.presentation.views.setting;

import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * Window around the {@link SettingsPanel}. The language is applied on the next start because the
 * resource bundles are loaded when the main window class is initialized.
 */
public final class SettingsDialog extends JDialog {

  public SettingsDialog(Window owner, GameOptions current, Consumer<GameOptions> onOk) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("settings.title"));
    setModal(true);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    SettingsPanel panel = new SettingsPanel(current, onOk, this::dispose);
    getContentPane().add(panel);
    getRootPane().setDefaultButton(panel.getSaveButton());
    getRootPane()
        .registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

    pack();
    setLocationRelativeTo(owner);
  }
}
