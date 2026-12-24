package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.BLACKOUTS;
import static micropolisj.gameplay.event.MicropolisMessage.NEED_POLICE;
import static micropolisj.gameplay.event.MicropolisMessage.NEED_RES;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** How often the same message is heard, in city time. */
class MessageRepeatsTest {
  private final MessageRepeats repeats = new MessageRepeats();

  private boolean wish(MicropolisMessage message, int cityTime) {
    return repeats.letsThrough(message, MessageSignal.WISH, cityTime);
  }

  private boolean urgent(int cityTime) {
    return repeats.letsThrough(BLACKOUTS, MessageSignal.URGENT, cityTime);
  }

  @Test
  void isSilentWithinAYear() {
    wish(NEED_RES, 100);

    assertThat(wish(NEED_RES, 147)).isFalse();
  }

  @Test
  void isHeardAgainAfterAYear() {
    wish(NEED_RES, 100);

    assertThat(wish(NEED_RES, 148)).isTrue();
  }

  @Test
  void keepsEachMessageApart() {
    wish(NEED_RES, 100);

    assertThat(wish(NEED_POLICE, 100)).isTrue();
  }

  @Test
  void anUrgentOneIsSilentWithinAQuarter() {
    urgent(100);

    assertThat(urgent(111)).isFalse();
  }

  @Test
  void anUrgentOneIsHeardAgainAfterAQuarter() {
    urgent(100);

    assertThat(urgent(112)).isTrue();
  }

  @Test
  void startsAnewWhenTimeGoesBack() {
    wish(NEED_RES, 100);
    wish(NEED_POLICE, 40);

    assertThat(wish(NEED_RES, 101)).isTrue();
  }

  @Test
  void startsAnewWhenForgotten() {
    wish(NEED_RES, 100);
    repeats.forget();

    assertThat(wish(NEED_RES, 100)).isTrue();
  }
}
