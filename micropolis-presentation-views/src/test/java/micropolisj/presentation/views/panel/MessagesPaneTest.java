package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.text.BadLocationException;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class MessagesPaneTest {
  private static final String BULLDOZE_MESSAGE = "Area must be bulldozed first.";

  @Test
  void messagesPaneAppendsDifferentMessagesOnSeparateLines() {
    MessagesPane pane = new MessagesPane();
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    pane.appendCityMessage(MicropolisMessage.NEED_COM);
    assertThat(text(pane)).contains("\n");
  }

  @Test
  void repeatedMessageDoesNotAddLine() {
    MessagesPane pane = new MessagesPane();
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    assertThat(text(pane)).doesNotContain("\n");
  }

  @Test
  void repeatedMessageShowsCount() {
    MessagesPane pane = new MessagesPane();
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    assertThat(text(pane)).contains("(x3)");
  }

  @Test
  void differentMessageAfterRepeatsStartsNewLine() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("A");
    pane.append("B");
    assertThat(text(pane)).startsWith("A (x2)\nB");
  }

  @Test
  void repeatAfterDifferentMessageCountsAgain() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("B");
    pane.append("B");
    assertThat(text(pane)).endsWith("B (x2)");
  }

  @Test
  void clearResetsRepeatCount() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("A");
    pane.clear();
    pane.append("A");
    assertThat(text(pane)).isEqualTo("A");
  }

  /** Reads the document itself: JTextPane.getText() joins lines with the platform separator. */
  private static String text(MessagesPane pane) {
    try {
      return pane.getDocument().getText(0, pane.getDocument().getLength());
    } catch (BadLocationException e) {
      throw new IllegalStateException("unexpected", e);
    }
  }
}
