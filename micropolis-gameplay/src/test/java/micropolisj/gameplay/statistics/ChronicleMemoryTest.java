package micropolisj.gameplay.statistics;

import static micropolisj.gameplay.statistics.ChronicleEvent.TORNADO;
import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The chronicle answers whether something has happened to the city. */
class ChronicleMemoryTest {

  private final Chronicle chronicle = new Chronicle();

  ChronicleMemoryTest() {
    chronicle.enter(TORNADO, 100);
  }

  @Test
  void knowsAMomentThatItRecorded() {
    chronicle.enter(TOWN, 200);

    assertThat(chronicle.hasHappened(TOWN)).isTrue();
  }

  @Test
  void knowsAMomentFromBeforeItWasKept() {
    chronicle.markPast(TOWN);

    assertThat(chronicle.hasHappened(TOWN)).isTrue();
  }

  @Test
  void doesNotKnowAMomentThatNeverHappened() {
    assertThat(chronicle.hasHappened(TOWN)).isFalse();
  }
}
