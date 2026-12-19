package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** Each line of the log knows what kind of message it is and when in the city it came. */
class MessageLogDetailsTest {
  private final MessageLog log = new MessageLog();

  private MessageKind kindOf(MicropolisMessage message) {
    log.appendCityMessage(message);
    return log.lines().get(0).kind();
  }

  @Test
  void marksAReportAsAnAlert() {
    assertThat(kindOf(MicropolisMessage.FIRE_REPORT)).isEqualTo(MessageKind.ALERT);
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
    log.startCity(() -> "Mar 1900");

    log.append("A");

    assertThat(log.lines().get(0).date()).isEqualTo("Mar 1900");
  }

  @Test
  void startingACityClearsTheLines() {
    log.append("A");

    log.startCity(() -> "Jan 1900");

    assertThat(log.lines()).isEmpty();
  }
}
