package micropolisj.presentation.window;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.compose.sidepanel.SidePanel;

/** Creates the side panel the way the window does: a ComposePanel only on the event thread. */
final class SidePanels {

  private SidePanels() {}

  static SidePanel create(MiniMapModel miniMap, NotificationBoard board) {
    AtomicReference<SidePanel> panel = new AtomicReference<>();
    try {
      SwingUtilities.invokeAndWait(() ->
          panel.set(new SidePanel(miniMap, new MessageLog(), board, InterfaceTheme.LIGHT, 1f)));
    } catch (InterruptedException | InvocationTargetException e) {
      throw new IllegalStateException("The side panel cannot be created", e);
    }
    return panel.get();
  }
}
