package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Dimension;
import java.awt.Graphics;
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

  private final transient DividerPlaces places;

  /** Whether the part keeps its size, set once by the factory that makes such a pane. */
  private boolean fixedSize;

  private boolean placed;

  /** The length of the pane along its divider axis when the divider was placed. */
  private int placedLength;

  /** Whether the pane was drawn, from which on the look and feel keeps the shares by itself. */
  private boolean painted;

  private boolean startFolded;

  private FoldingPane(
      int orientation, JComponent leading, JComponent trailing, JComponent part, String key) {
    super(orientation, true, leading, trailing);
    boolean partLeads = part.equals(leading);
    places = new DividerPlaces(this, part);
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
   * The part on the left of the main one that folds but keeps its width, as the tools left of the
   * map.
   *
   * @param key the text in the bundle that names the part
   */
  public static FoldingPane fixedLeftOf(JComponent part, JComponent main, String key) {
    FoldingPane pane = new FoldingPane(HORIZONTAL_SPLIT, part, main, part, key);
    pane.fixedSize = true;
    // no grip dots and no resize cursor, which would promise a resizing that does not happen
    pane.putClientProperty(FlatClientProperties.STYLE, "style: plain");
    FoldArrows.keepArrowCursor(pane);
    return pane;
  }

  /** The part on the right of the main one, as the side panel right of the map. */
  public static FoldingPane rightOf(JComponent main, JComponent part, String key) {
    return new FoldingPane(HORIZONTAL_SPLIT, main, part, part, key);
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
    startFolded = true;
    if (placed) {
      setDividerLocation(places.folded());
    }
  }

  /** Gives a folded part its preferred size back, and leaves an unfolded one as it is. */
  public void unfold() {
    if (!isFolded()) {
      return;
    }
    startFolded = false;
    if (placed) {
      setDividerLocation(places.unfolded());
    }
  }

  public boolean isFolded() {
    return placed ? places.folds(getDividerLocation()) : startFolded;
  }

  /**
   * Places the divider on the first layout, because the look and feel would give the parts their
   * preferred sizes only if they fit and otherwise take the room from one of them. A window that is
   * maximized before it is shown grows the pane afterwards, and the look and feel keeps the divider
   * at its place until the first drawing, so that the part would swallow the new room: place it
   * again for each size until then.
   */
  @Override
  public void doLayout() {
    if (isSized() && (!placed || (!painted && places.paneLength() != placedLength))) {
      placed = true;
      placedLength = places.paneLength();
      setDividerLocation(startFolded ? places.folded() : places.unfolded());
    }
    super.doLayout();
  }

  @Override
  public void paint(Graphics graphics) {
    painted = true;
    super.paint(graphics);
  }

  /**
   * Moves the divider; a part of fixed size only folds, when the divider is moved more than halfway
   * towards folding it, and keeps its size otherwise.
   */
  @Override
  public void setDividerLocation(int location) {
    super.setDividerLocation(fixedSize && placed ? places.nearest(location) : location);
  }

  // the look and feel makes a new divider, which needs the explanation again
  @Override
  public void updateUI() {
    super.updateUI();
    FoldArrows.explain(this);
    if (fixedSize) {
      FoldArrows.keepArrowCursor(this);
    }
  }

  /** Whether the pane has its size, which the limits of the divider follow. */
  private boolean isSized() {
    return getWidth() > 0 && getHeight() > 0;
  }
}
