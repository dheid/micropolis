package micropolisj.presentation.window;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.evaluation.ChosenMeasures;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.evaluation.PlayerMeasures;
import micropolisj.presentation.compose.sidepanel.SidePanel;

/** Creates the side panel the way the window does: a ComposePanel only on the event thread. */
final class SidePanels {

  private SidePanels() {}

  static SidePanel create(WindowViews views, NotificationBoard board) {
    AtomicReference<SidePanel> panel = new AtomicReference<>();
    try {
      EventQueue.invokeAndWait(() ->
          panel.set(
              new SidePanel(
                  views,
                  new MessageLog(),
                  board,
                  InterfaceTheme.LIGHT,
                  1f,
                  new PlayerMeasures(
                      new ChosenMeasures(new FakePreferenceStore()),
                      new DialogHost(),
                      question -> {}))));
    } catch (InterruptedException | InvocationTargetException e) {
      throw new IllegalStateException("The side panel cannot be created", e);
    }
    return panel.get();
  }
}
