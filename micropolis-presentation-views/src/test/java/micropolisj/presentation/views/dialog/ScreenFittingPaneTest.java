package micropolisj.presentation.views.dialog;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class ScreenFittingPaneTest {
  private final JPanel content = new JPanel(null);
  private final JButton bottom = new JButton("bottom");

  private ScreenFittingPane pane(int maxWidth, int maxHeight) {
    content.setPreferredSize(new Dimension(300, 600));
    bottom.setBounds(0, 560, 100, 40);
    content.add(bottom);
    return new ScreenFittingPane(content, new Dimension(maxWidth, maxHeight));
  }

  @Test
  void keepsTheSizeOfContentThatFits() {
    assertThat(pane(1000, 1000).getPreferredSize()).isEqualTo(new Dimension(300, 600));
  }

  @Test
  void isNoTallerThanAllowed() {
    assertThat(pane(1000, 400).getPreferredSize().height).isEqualTo(400);
  }

  @Test
  void makesRoomForTheScrollBarBesideTallContent() {
    ScreenFittingPane pane = pane(1000, 400);

    assertThat(pane.getPreferredSize().width)
        .isEqualTo(300 + pane.getVerticalScrollBar().getPreferredSize().width);
  }

  @Test
  void scrollsToTheControlThatGetsTheFocus() {
    ScreenFittingPane pane = pane(1000, 400);
    pane.setSize(pane.getPreferredSize());
    pane.doLayout();
    pane.getViewport().doLayout();

    FocusEvent event = new FocusEvent(bottom, FocusEvent.FOCUS_GAINED);
    for (FocusListener listener : bottom.getFocusListeners()) {
      listener.focusGained(event);
    }

    assertThat(pane.getViewport().getViewRect().y).isEqualTo(200);
  }
}
