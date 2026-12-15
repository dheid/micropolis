package micropolisj.presentation.window;

import java.util.List;
import javax.swing.JComponent;

/** The panes beside the map that the Esc key closes, one per key press. */
final class SidePanes {
  private final List<JComponent> panes;

  /** The panes in the order in which they are closed. */
  SidePanes(JComponent... panes) {
    this.panes = List.of(panes);
  }

  /** Closes the first open pane, if there is one. */
  void closeOne() {
    panes.stream()
        .filter(JComponent::isVisible)
        .findFirst()
        .ifPresent(pane -> pane.setVisible(false));
  }
}
