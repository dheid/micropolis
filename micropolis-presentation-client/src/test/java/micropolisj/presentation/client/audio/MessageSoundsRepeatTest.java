package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.BLACKOUTS;
import static micropolisj.gameplay.event.MicropolisMessage.HIGH_CRIME;
import static micropolisj.gameplay.event.MicropolisMessage.NEED_RES;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** When a message that was heard before is heard again. */
class MessageSoundsRepeatTest {
  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @Test
  void playsTheSameWarningOnlyOnceAYear() {
    fixture.receive(HIGH_CRIME, 100);
    fixture.receive(HIGH_CRIME, 120);

    assertThat(fixture.played()).containsExactly("modern/news-warning");
  }

  @Test
  void isHeardAgainInAnotherCity() {
    fixture.receive(NEED_RES, 100);
    fixture.getNews().cityReplaced();
    fixture.receive(NEED_RES, 101);

    assertThat(fixture.played()).hasSize(2);
  }

  @Test
  void aWarningDoesNotSpeakOverAnEmergencyOfTheSameWeek() {
    fixture.receive(BLACKOUTS, 100);
    fixture.receive(HIGH_CRIME, 100);

    assertThat(fixture.played()).containsExactly("modern/news-urgent");
  }

  @Test
  void anEmergencyIsHeardThoughAWarningCameFirst() {
    fixture.receive(HIGH_CRIME, 100);
    fixture.receive(BLACKOUTS, 100);

    assertThat(fixture.played()).endsWith("modern/news-urgent");
  }

  @Test
  void aWarningHeldBackIsHeardLater() {
    fixture.receive(BLACKOUTS, 100);
    fixture.receive(HIGH_CRIME, 100);
    fixture.receive(HIGH_CRIME, 101);

    assertThat(fixture.played()).endsWith("modern/news-warning");
  }

  @Test
  void aMessageWithoutASoundInTheClassicModeDoesNotCount() {
    fixture.getSet().set(SoundSet.classic());
    fixture.receive(NEED_RES, 100);
    fixture.getSet().set(SoundSet.modern());
    fixture.receive(NEED_RES, 101);

    assertThat(fixture.played()).containsExactly("modern/news-wish");
  }
}
