package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** Recurring advice is news once, until the problem had gone in between. */
class AdviceMemoryTest {
  private final AdviceMemory memory = new AdviceMemory();

  @Test
  void takesTheFirstAdviceAsNews() {
    assertThat(memory.isNews(MicropolisMessage.HIGH_CRIME, 100)).isTrue();
  }

  @Test
  void takesTheRepeatOfTheNextCycleAsNoNews() {
    memory.isNews(MicropolisMessage.HIGH_CRIME, 100);

    assertThat(memory.isNews(MicropolisMessage.HIGH_CRIME, 164)).isFalse();
  }

  @Test
  void staysSilentThroughManyRepeats() {
    memory.isNews(MicropolisMessage.HIGH_TRAFFIC, 100);
    memory.isNews(MicropolisMessage.HIGH_TRAFFIC, 164);

    assertThat(memory.isNews(MicropolisMessage.HIGH_TRAFFIC, 228)).isFalse();
  }

  @Test
  void takesAdviceAfterASkippedCycleAsNews() {
    memory.isNews(MicropolisMessage.HIGH_POLLUTION, 100);

    assertThat(memory.isNews(MicropolisMessage.HIGH_POLLUTION, 228)).isTrue();
  }

  @Test
  void takesAdviceAsNewsWhenTheClockWentBack() {
    memory.isNews(MicropolisMessage.HIGH_CRIME, 100);

    assertThat(memory.isNews(MicropolisMessage.HIGH_CRIME, 36)).isTrue();
  }

  @Test
  void takesEveryReportAsNews() {
    memory.isNews(MicropolisMessage.FIRE_REPORT, 100);

    assertThat(memory.isNews(MicropolisMessage.FIRE_REPORT, 101)).isTrue();
  }

  @Test
  void forgetsForAnotherCity() {
    memory.isNews(MicropolisMessage.HIGH_CRIME, 100);
    memory.forget();

    assertThat(memory.isNews(MicropolisMessage.HIGH_CRIME, 164)).isTrue();
  }

  @Test
  void takesTheRepeatedWarningOfRisingCrimeAsNoNews() {
    memory.isNews(MicropolisMessage.CRIME_RISING, 107);

    assertThat(memory.isNews(MicropolisMessage.CRIME_RISING, 171)).isFalse();
  }

  @Test
  void takesTheRepeatedWarningOfRisingPollutionAsNoNews() {
    memory.isNews(MicropolisMessage.POLLUTION_RISING, 100);

    assertThat(memory.isNews(MicropolisMessage.POLLUTION_RISING, 164)).isFalse();
  }

  @Test
  void takesTheRepeatedWarningOfLowFundsAsNoNews() {
    memory.isNews(MicropolisMessage.FUNDS_RUNNING_LOW, 116);

    assertThat(memory.isNews(MicropolisMessage.FUNDS_RUNNING_LOW, 180)).isFalse();
  }
}
