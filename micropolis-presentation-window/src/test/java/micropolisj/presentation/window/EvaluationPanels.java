package micropolisj.presentation.window;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.compose.evaluation.EvaluationPanel;

/**
 * Creates the evaluation panel the way the window does: a ComposePanel only on the event thread.
 */
final class EvaluationPanels {

  private EvaluationPanels() {}

  static EvaluationPanel create() {
    AtomicReference<EvaluationPanel> panel = new AtomicReference<>();
    try {
      SwingUtilities.invokeAndWait(() -> panel.set(new EvaluationPanel(InterfaceTheme.LIGHT, 1f)));
    } catch (InterruptedException | InvocationTargetException e) {
      throw new IllegalStateException("The evaluation panel cannot be created", e);
    }
    return panel.get();
  }
}
