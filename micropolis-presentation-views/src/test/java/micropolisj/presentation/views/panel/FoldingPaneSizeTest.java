package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

/** Which parts the player may make wider or narrower by dragging the divider. */
class FoldingPaneSizeTest {
  private static final String NAME = "main.tools_caption";

  private final JPanel part = sized(80);
  private final JPanel main = sized(300);

  private static JPanel sized(int width) {
    JPanel panel = new JPanel();
    panel.setPreferredSize(new Dimension(width, 200));
    return panel;
  }

  private static FoldingPane laidOut(FoldingPane pane) {
    pane.setSize(500, 300);
    pane.doLayout();
    return pane;
  }

  private static void drag(FoldingPane pane, int location) {
    pane.setDividerLocation(location);
    pane.doLayout();
  }

  @Test
  void givesATrailingPartItsPreferredWidth() {
    laidOut(FoldingPane.rightOf(main, part, NAME));

    assertThat(part.getWidth()).isEqualTo(80);
  }

  @Test
  void letsThePlayerResizeATrailingPart() {
    FoldingPane pane = laidOut(FoldingPane.rightOf(main, part, NAME));

    drag(pane, 300);

    assertThat(part.getWidth()).isEqualTo(500 - 300 - pane.getDividerSize());
  }

  @Test
  void keepsTheWidthOfAFixedPart() {
    FoldingPane pane = laidOut(FoldingPane.fixedLeftOf(part, main, NAME));

    drag(pane, 150);

    assertThat(part.getWidth()).isEqualTo(80);
  }

  @Test
  void keepsAFixedPartDraggedLessThanHalfway() {
    FoldingPane pane = laidOut(FoldingPane.fixedLeftOf(part, main, NAME));

    drag(pane, 50);

    assertThat(part.getWidth()).isEqualTo(80);
  }

  @Test
  void foldsAFixedPartDraggedMoreThanHalfway() {
    FoldingPane pane = laidOut(FoldingPane.fixedLeftOf(part, main, NAME));

    drag(pane, 30);

    assertThat(part.getWidth()).isZero();
  }

  @Test
  void keepsThePreferredWidthWhenTheWindowGrowsBeforeItIsShown() {
    FoldingPane pane = laidOut(FoldingPane.rightOf(main, part, NAME));

    pane.setSize(1000, 300);
    pane.doLayout();

    assertThat(part.getWidth()).isEqualTo(80);
  }
}
