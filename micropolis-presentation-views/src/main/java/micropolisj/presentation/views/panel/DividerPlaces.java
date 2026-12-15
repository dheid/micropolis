package micropolisj.presentation.views.panel;

import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JSplitPane;

/** Where the divider of a folding pane stands when its part is folded or unfolded. */
final class DividerPlaces {
  private final JSplitPane pane;
  private final JComponent part;
  private final boolean partLeads;

  DividerPlaces(JSplitPane pane, JComponent part) {
    this.pane = pane;
    this.part = part;
    this.partLeads = part.equals(pane.getLeftComponent());
  }

  /** The length of the pane along its divider axis. */
  int paneLength() {
    return pane.getOrientation() == JSplitPane.HORIZONTAL_SPLIT
        ? pane.getWidth()
        : pane.getHeight();
  }

  /** Where the part is folded away. */
  int folded() {
    return partLeads ? pane.getMinimumDividerLocation() : pane.getMaximumDividerLocation();
  }

  /** Where the part has its preferred size, as far as the main one keeps its minimum. */
  int unfolded() {
    Dimension preferred = part.getPreferredSize();
    int partLength =
        pane.getOrientation() == JSplitPane.HORIZONTAL_SPLIT ? preferred.width : preferred.height;
    return partLeads
        ? Math.min(pane.getMaximumDividerLocation(), pane.getMinimumDividerLocation() + partLength)
        : Math.max(pane.getMinimumDividerLocation(), pane.getMaximumDividerLocation() - partLength);
  }

  /** Whether the divider at the location folds the part away. */
  boolean folds(int location) {
    return partLeads ? location <= folded() : location >= folded();
  }

  /** The place nearer to the location: folded or unfolded. */
  int nearest(int location) {
    int folded = folded();
    int unfolded = unfolded();
    return Math.abs(location - folded) < Math.abs(location - unfolded) ? folded : unfolded;
  }
}
