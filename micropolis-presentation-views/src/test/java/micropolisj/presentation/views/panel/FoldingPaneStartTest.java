package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

/** Where the divider of a folding pane starts: the part gets its size, the main one its minimum. */
class FoldingPaneStartTest {
  private static final String NAME = "main.tools_caption";

  private final JPanel part = new JPanel();
  private final JPanel main = new JPanel();

  FoldingPaneStartTest() {
    part.setPreferredSize(new Dimension(80, 300));
    main.setPreferredSize(new Dimension(300, 300));
    main.setMinimumSize(new Dimension(50, 120));
  }

  private static void layOut(FoldingPane pane, int width, int height) {
    pane.setSize(width, height);
    pane.doLayout();
  }

  @Test
  void givesALeadingPartItsPreferredSize() {
    FoldingPane pane = FoldingPane.above(part, main, NAME);

    layOut(pane, 500, 600);

    assertThat(part.getHeight()).isEqualTo(300);
  }

  @Test
  void givesATrailingPartItsPreferredSize() {
    FoldingPane pane = FoldingPane.below(main, part, NAME);

    layOut(pane, 500, 600);

    assertThat(part.getHeight()).isEqualTo(300);
  }

  @Test
  void leavesTheMainPartItsMinimumWhenThePartIsTooLarge() {
    FoldingPane pane = FoldingPane.below(main, part, NAME);

    layOut(pane, 500, 200);

    assertThat(main.getHeight()).isEqualTo(120);
  }
}
