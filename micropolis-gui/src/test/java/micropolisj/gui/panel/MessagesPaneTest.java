package micropolisj.gui.panel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class MessagesPaneTest {
  private static final String BULLDOZE_MESSAGE = "Area must be bulldozed first.";

  @Test
  void messagesPaneAppendsDifferentMessagesOnSeparateLines() {
    MessagesPane pane = new MessagesPane();
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    pane.appendCityMessage(MicropolisMessage.NEED_COM);
    assertThat(pane.getText()).contains("\n");
  }

  @Test
  void repeatedMessageDoesNotAddLine() {
    MessagesPane pane = new MessagesPane();
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    assertThat(pane.getText()).doesNotContain("\n");
  }

  @Test
  void repeatedMessageShowsCount() {
    MessagesPane pane = new MessagesPane();
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    pane.append(BULLDOZE_MESSAGE);
    assertThat(pane.getText()).contains("(×3)");
  }

  @Test
  void differentMessageAfterRepeatsStartsNewLine() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("A");
    pane.append("B");
    assertThat(pane.getText()).startsWith("A (×2)\nB");
  }

  @Test
  void repeatAfterDifferentMessageCountsAgain() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("B");
    pane.append("B");
    assertThat(pane.getText()).endsWith("B (×2)");
  }

  @Test
  void clearResetsRepeatCount() {
    MessagesPane pane = new MessagesPane();
    pane.append("A");
    pane.append("A");
    pane.clear();
    pane.append("A");
    assertThat(pane.getText()).isEqualTo("A");
  }
}
