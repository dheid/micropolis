package micropolisj.gui;

import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/**
 * Window around the {@link SettingsPanel}. The language is applied on the next start because the
 * resource bundles are loaded when the main window class is initialized.
 */
final class SettingsDialog extends JDialog {

  SettingsDialog(MainWindow owner, GameOptions current, Consumer<GameOptions> onOk) {
    super(owner);
    setTitle(MainWindow.strings.getString("settings.title"));
    setModal(true);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    SettingsPanel panel = new SettingsPanel(current, onOk, this::dispose);
    getContentPane().add(panel);
    getRootPane().setDefaultButton(panel.getOkButton());
    getRootPane()
        .registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

    pack();
    setLocationRelativeTo(owner);
  }
}
