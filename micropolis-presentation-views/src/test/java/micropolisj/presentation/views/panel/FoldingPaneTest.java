package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

/** A part beside the main one that its divider folds away and back. */
class FoldingPaneTest {
  private static final String NAME = "main.tools_caption";

  private final JPanel part = sized(80, 60);
  private final JPanel main = sized(300, 200);

  private static JPanel sized(int width, int height) {
    JPanel panel = new JPanel();
    panel.setPreferredSize(new Dimension(width, height));
    return panel;
  }

  private static void layOut(FoldingPane pane, int width, int height) {
    pane.setSize(width, height);
    pane.doLayout();
  }

  @Test
  void showsTheLeadingPartAtFirst() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);

    layOut(pane, 500, 300);

    assertThat(part.getWidth()).isEqualTo(80);
  }

  @Test
  void foldsTheLeadingPartAway() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);
    layOut(pane, 500, 300);

    pane.fold();
    pane.doLayout();

    assertThat(part.getWidth()).isZero();
  }

  @Test
  void unfoldsTheLeadingPartToItsPreferredSize() {
    FoldingPane pane = FoldingPane.above(part, main, NAME);
    layOut(pane, 500, 300);
    pane.fold();
    pane.doLayout();

    pane.unfold();
    pane.doLayout();

    assertThat(part.getHeight()).isEqualTo(60);
  }

  @Test
  void keepsAFoldedPartFoldedWhenItGrows() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);
    layOut(pane, 500, 300);
    pane.fold();
    pane.doLayout();

    layOut(pane, 900, 300);

    assertThat(part.getWidth()).isZero();
  }

  @Test
  void canStartWithTheTrailingPartFolded() {
    FoldingPane pane = FoldingPane.foldedBelow(main, part, NAME);

    layOut(pane, 500, 400);

    assertThat(part.getHeight()).isZero();
  }

  @Test
  void unfoldsTheTrailingPartToItsPreferredSize() {
    FoldingPane pane = FoldingPane.below(main, part, NAME);
    pane.fold();
    layOut(pane, 500, 400);

    pane.unfold();
    pane.doLayout();

    assertThat(part.getHeight()).isEqualTo(60);
  }

  @Test
  void tellsWhetherThePartIsFolded() {
    FoldingPane pane = FoldingPane.below(main, part, NAME);
    pane.fold();
    layOut(pane, 500, 400);

    assertThat(pane.isFolded()).isTrue();
  }

  @Test
  void tellsWhetherThePartIsUnfolded() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);

    layOut(pane, 500, 300);

    assertThat(pane.isFolded()).isFalse();
  }
}
