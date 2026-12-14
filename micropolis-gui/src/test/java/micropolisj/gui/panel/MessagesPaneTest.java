package micropolisj.gui.panel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class MessagesPaneTest {

  @Test
  void messagesPaneAppendsMessagesOnSeparateLines() {
    MessagesPane pane = new MessagesPane();
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    pane.appendCityMessage(MicropolisMessage.NEED_RES);
    assertThat(pane.getText()).contains("\n");
  }
}
