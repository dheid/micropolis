package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.Test;

/** Each line of the log knows what kind of message it is and when in the city it came. */
class MessageLogDetailsTest {
  private final MessageLog log = new MessageLog();

  private MessageKind kindOf(MicropolisMessage message) {
    log.appendCityMessage(message, null);
    return log.lines().get(0).kind();
  }

  @Test
  void marksAProblemAsAnAlert() {
    assertThat(kindOf(MicropolisMessage.HIGH_CRIME)).isEqualTo(MessageKind.ALERT);
  }

  @Test
  void marksAMilestone() {
    assertThat(kindOf(MicropolisMessage.POP_2K_REACHED)).isEqualTo(MessageKind.MILESTONE);
  }

  @Test
  void marksAdvice() {
    assertThat(kindOf(MicropolisMessage.NEED_RES)).isEqualTo(MessageKind.ADVICE);
  }

  @Test
  void datesALineWithTheDateOfTheCity() {
    log.startCity(() -> 0);

    log.append("A");

    assertThat(log.lines().get(0).date()).isEqualTo(GameFormats.date(0));
  }

  @Test
  void startingACityClearsTheLines() {
    log.append("A");

    log.startCity(() -> 0);

    assertThat(log.lines()).isEmpty();
  }
}
