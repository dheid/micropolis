package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JSplitPane;

/**
 * A part beside the main one, with a divider between them: the arrow on the divider folds the part
 * away and back, dragging the divider resizes it, and F8 reaches the divider with the keyboard.
 * FlatLaf shows only the arrow that folds the part ({@code JSplitPane.expandableSide}); the main
 * one takes all room the window gains, so that a folded part stays folded.
 */
public final class FoldingPane extends JSplitPane {
  private static final long serialVersionUID = 1L;

  private final JComponent part;
  private final boolean partLeads;
  private boolean placed;
  private boolean startFolded;

  private FoldingPane(
      int orientation, JComponent leading, JComponent trailing, JComponent part, String key) {
    super(orientation, true, leading, trailing);
    this.part = part;
    this.partLeads = part.equals(leading);
    part.setMinimumSize(new Dimension());
    setOneTouchExpandable(true);
    setResizeWeight(partLeads ? 0.0 : 1.0);
    putClientProperty(
        FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE,
        partLeads
            ? FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE_RIGHT
            : FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE_LEFT);
    getAccessibleContext().setAccessibleName(STRINGS.getString(key));
    FoldArrows.explain(this);
  }

  /**
   * The part on the left of the main one, as the tools left of the map.
   *
   * @param key the text in the bundle that names the part
   */
  public static FoldingPane leftOf(JComponent part, JComponent main, String key) {
    return new FoldingPane(HORIZONTAL_SPLIT, part, main, part, key);
  }

  /** The part above the main one, as the mini map. */
  public static FoldingPane above(JComponent part, JComponent main, String key) {
    return new FoldingPane(VERTICAL_SPLIT, part, main, part, key);
  }

  /** The part below the main one, as the graphs below the map. */
  public static FoldingPane below(JComponent main, JComponent part, String key) {
    return new FoldingPane(VERTICAL_SPLIT, main, part, part, key);
  }

  /** The part below the main one, folded until it is asked for. */
  public static FoldingPane foldedBelow(JComponent main, JComponent part, String key) {
    FoldingPane pane = below(main, part, key);
    pane.fold();
    return pane;
  }

  /** Folds the part away; before the first layout, as soon as the pane has its size. */
  public void fold() {
    if (placed) {
      setDividerLocation(partLeads ? getMinimumDividerLocation() : getMaximumDividerLocation());
    } else {
      startFolded = true;
    }
  }

  /** Gives a folded part its preferred size back, and leaves an unfolded one as it is. */
  public void unfold() {
    if (!isFolded()) {
      return;
    }
    startFolded = false;
    if (placed) {
      showPart();
    }
  }

  public boolean isFolded() {
    if (!placed) {
      return startFolded;
    }
    return partLeads
        ? getDividerLocation() <= getMinimumDividerLocation()
        : getDividerLocation() >= getMaximumDividerLocation();
  }

  /**
   * Places the divider on the first layout, because the look and feel would give the parts their
   * preferred sizes only if they fit and otherwise take the room from one of them.
   */
  @Override
  public void doLayout() {
    if (!placed && isSized()) {
      placed = true;
      if (startFolded) {
        fold();
      } else {
        showPart();
      }
    }
    super.doLayout();
  }

  /** Gives the part its preferred size, as far as the main one keeps its minimum. */
  private void showPart() {
    Dimension preferred = part.getPreferredSize();
    int partLength = getOrientation() == HORIZONTAL_SPLIT ? preferred.width : preferred.height;
    setDividerLocation(
        partLeads
            ? Math.min(getMaximumDividerLocation(), getMinimumDividerLocation() + partLength)
            : Math.max(getMinimumDividerLocation(), getMaximumDividerLocation() - partLength));
  }

  // the look and feel makes a new divider, which needs the explanation again
  @Override
  public void updateUI() {
    super.updateUI();
    FoldArrows.explain(this);
  }

  /** Whether the pane has its size, which the limits of the divider follow. */
  private boolean isSized() {
    return getWidth() > 0 && getHeight() > 0;
  }
}
