package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.junit.jupiter.api.Test;

class MessageLogTest {
  private static final String BULLDOZE_MESSAGE = "Area must be bulldozed first.";

  @Test
  void appendsCityMessageInLanguageOfPlayer() {
    MessageLog log = new MessageLog();
    log.appendCityMessage(MicropolisMessage.NEED_RES, null);
    assertThat(log.lines())
        .containsExactly(
            new MessageLine(
                new LocalizedBundle("strings.CityMessages").getString("NEED_RES"),
                1,
                MessageKind.ADVICE,
                "",
                null));
  }

  @Test
  void startsEmpty() {
    assertThat(new MessageLog().lines()).isEmpty();
  }

  @Test
  void appendsDifferentMessagesAsSeparateLines() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.append("B");
    assertThat(log.lines())
        .containsExactly(
            new MessageLine("A", 1, MessageKind.ADVICE, "", null),
            new MessageLine("B", 1, MessageKind.ADVICE, "", null));
  }

  @Test
  void repeatedMessageCountsInsteadOfAddingLine() {
    MessageLog log = new MessageLog();
    log.append(BULLDOZE_MESSAGE);
    log.append(BULLDOZE_MESSAGE);
    log.append(BULLDOZE_MESSAGE);
    assertThat(log.lines())
        .containsExactly(new MessageLine(BULLDOZE_MESSAGE, 3, MessageKind.ADVICE, "", null));
  }

  @Test
  void differentMessageAfterRepeatsStartsNewLine() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.append("A");
    log.append("B");
    assertThat(log.lines())
        .containsExactly(
            new MessageLine("A", 2, MessageKind.ADVICE, "", null),
            new MessageLine("B", 1, MessageKind.ADVICE, "", null));
  }

  @Test
  void repeatAfterDifferentMessageCountsAgain() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.append("B");
    log.append("B");
    assertThat(log.lines()).last().isEqualTo(new MessageLine("B", 2, MessageKind.ADVICE, "", null));
  }

  @Test
  void clearRemovesAllLines() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.clear();
    assertThat(log.lines()).isEmpty();
  }

  @Test
  void clearResetsRepeatCount() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.append("A");
    log.clear();
    log.append("A");
    assertThat(log.lines()).containsExactly(new MessageLine("A", 1, MessageKind.ADVICE, "", null));
  }

  @Test
  void notifiesListenersOfEveryChange() {
    MessageLog log = new MessageLog();
    int[] changes = {0};
    log.subscribe(() -> changes[0]++);
    log.append("A");
    log.append("A");
    assertThat(changes[0]).isEqualTo(2);
  }
}
