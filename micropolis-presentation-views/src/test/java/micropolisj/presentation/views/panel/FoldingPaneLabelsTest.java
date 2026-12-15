package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Cursor;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import org.junit.jupiter.api.Test;

/** The divider of a folding pane explains itself and shows only what the player can do with it. */
class FoldingPaneLabelsTest {
  private static final String NAME = "main.tools_caption";

  private final JPanel part = new JPanel();
  private final JPanel main = new JPanel();

  @Test
  void offersOnlyTheArrowThatFoldsALeadingPart() {
    assertThat(
            FoldingPane.fixedLeftOf(part, main, NAME)
                .getClientProperty(FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE))
        .isEqualTo(FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE_RIGHT);
  }

  @Test
  void offersOnlyTheArrowThatFoldsATrailingPart() {
    assertThat(
            FoldingPane.below(main, part, NAME)
                .getClientProperty(FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE))
        .isEqualTo(FlatClientProperties.SPLIT_PANE_EXPANDABLE_SIDE_LEFT);
  }

  @Test
  void showsNoGripOnTheDividerOfAFixedPart() {
    assertThat(
            FoldingPane.fixedLeftOf(part, main, NAME).getClientProperty(FlatClientProperties.STYLE))
        .isEqualTo("style: plain");
  }

  @Test
  void keepsTheArrowCursorOnTheDividerOfAFixedPart() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);

    assertThat(((BasicSplitPaneUI) pane.getUI()).getDivider().getCursor().getType())
        .isEqualTo(Cursor.DEFAULT_CURSOR);
  }

  @Test
  void showsTheResizeCursorOnTheDividerOfAResizablePart() {
    FoldingPane pane = FoldingPane.rightOf(main, part, NAME);

    assertThat(((BasicSplitPaneUI) pane.getUI()).getDivider().getCursor().getType())
        .isEqualTo(Cursor.E_RESIZE_CURSOR);
  }

  @Test
  void namesThePartForScreenReaders() {
    assertThat(FoldingPane.fixedLeftOf(part, main, NAME).getAccessibleContext().getAccessibleName())
        .isEqualTo(GuiStrings.STRINGS.getString(NAME));
  }

  @Test
  void explainsTheArrowsOfTheDivider() {
    FoldingPane pane = FoldingPane.fixedLeftOf(part, main, NAME);

    assertThat(Snapshot.parts(((BasicSplitPaneUI) pane.getUI()).getDivider(), JButton.class))
        .isNotEmpty()
        .allMatch(arrow -> arrow.getToolTipText() != null && !arrow.getToolTipText().isBlank());
  }
}
