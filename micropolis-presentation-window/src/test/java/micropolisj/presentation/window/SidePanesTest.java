package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class SidePanesTest {

  private final JPanel first = new JPanel();
  private final JPanel second = new JPanel();
  private final SidePanes panes = new SidePanes(first, second);

  @Test
  void closesTheFirstOpenPane() {
    panes.closeOne();

    assertThat(first.isVisible()).isFalse();
  }

  @Test
  void leavesTheOtherPanesOpen() {
    panes.closeOne();

    assertThat(second.isVisible()).isTrue();
  }

  @Test
  void closesTheNextPaneOnceTheFirstIsClosed() {
    first.setVisible(false);

    panes.closeOne();

    assertThat(second.isVisible()).isFalse();
  }
}
