package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.HIGH_CRIME;
import static micropolisj.gameplay.event.MicropolisMessage.POP_10K_REACHED;
import static micropolisj.gameplay.event.MicropolisMessage.POP_2K_REACHED;
import static micropolisj.gameplay.event.MicropolisMessage.SCENARIO_WON;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Musical signals that come close together, in real time, because the city may run fast. */
class MusicalSignalsOverlapTest {
  private static final int YEAR = 48;

  /** The length of the milestone with its reverb. */
  private static final int WHOLE_MILESTONE = 3_400;

  private static final String MILESTONE = "modern/milestone";

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @BeforeEach
  void reachAMilestone() {
    fixture.receive(POP_2K_REACHED, 0);
  }

  private void receiveAfter(int milliseconds, MicropolisMessage message, int cityTime) {
    fixture.getClock().addAndGet(milliseconds);
    fixture.getNews().received(message, /* location= */ null, cityTime);
  }

  @Test
  void doesNotStartAnotherSignalWhileOnePlays() {
    receiveAfter(WHOLE_MILESTONE - 1, SCENARIO_WON, 1);

    assertThat(fixture.played()).containsExactly(MILESTONE);
  }

  @Test
  void doesNotRestartTheSameSignalThoughAYearHasPassedInAFastCity() {
    receiveAfter(WHOLE_MILESTONE - 1, POP_2K_REACHED, YEAR);

    assertThat(fixture.played()).containsExactly(MILESTONE);
  }

  @Test
  void doesNotLowerTheMusicASecondTimeWhileOnePlays() {
    receiveAfter(1_000, SCENARIO_WON, 1);

    assertThat(fixture.getMusicLowered()).hasSize(1);
  }

  @Test
  void isStillHeardToItsEndWhenAnotherCityIsPlayed() {
    fixture.getNews().cityReplaced();
    receiveAfter(1_000, SCENARIO_WON, 1);

    assertThat(fixture.played()).containsExactly(MILESTONE);
  }

  @Test
  void playsAnotherSignalOnceTheFirstHasRungOut() {
    receiveAfter(WHOLE_MILESTONE, SCENARIO_WON, 1);

    assertThat(fixture.played()).containsExactly(MILESTONE, "modern/scenario-won");
  }

  @Test
  void doesNotCountANewsAsHeardThatWasHeldBack() {
    receiveAfter(1_000, POP_10K_REACHED, 1);
    receiveAfter(WHOLE_MILESTONE, POP_10K_REACHED, 2);

    assertThat(fixture.played()).containsExactly(MILESTONE, MILESTONE);
  }

  @Test
  void letsOtherNewsBeHeardMeanwhile() {
    receiveAfter(1_000, HIGH_CRIME, 1);

    assertThat(fixture.played()).containsExactly(MILESTONE, "modern/news-warning");
  }

  @Test
  void isNotSilencedByAClockThatWasSetBack() {
    receiveAfter(-10_000, SCENARIO_WON, 1);

    assertThat(fixture.played()).containsExactly(MILESTONE, "modern/scenario-won");
  }
}
