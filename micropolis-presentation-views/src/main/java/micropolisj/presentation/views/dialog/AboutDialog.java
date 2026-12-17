package micropolisj.presentation.views.dialog;

import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.DesktopBrowser;
import micropolisj.subsystem.platform.RuntimeInfo;

/** Window around the {@link AboutPanel}. */
public final class AboutDialog extends JDialog {
  private static final long serialVersionUID = 1L;

  /** Shows {@code title}, the component that draws the name of the game. */
  public AboutDialog(Window owner, JComponent title) {
    super(owner);
    setTitle(GuiStrings.STRINGS.getString("main.about_caption"));
    setModal(true);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    AboutPanel panel =
        new AboutPanel(
            BuildInfo.current(),
            RuntimeInfo.current(),
            title,
            new DesktopBrowser(),
            text -> getToolkit().getSystemClipboard().setContents(new StringSelection(text), null),
            this::dispose);
    getContentPane().add(panel);
    getRootPane().setDefaultButton(panel.getCloseButton());
    getRootPane()
        .registerKeyboardAction(
            evt -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

    pack();
    setLocationRelativeTo(owner);
  }
}
