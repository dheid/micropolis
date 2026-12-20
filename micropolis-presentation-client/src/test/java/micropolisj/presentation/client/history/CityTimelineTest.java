package micropolisj.presentation.client.history;

import static micropolisj.presentation.client.history.Moments.disaster;
import static micropolisj.presentation.client.history.Moments.left;
import static micropolisj.presentation.client.history.Moments.year;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class CityTimelineTest {

  private final CityTimeline timeline = new CityTimeline();

  private void play(int... years) {
    IntStream.of(years).forEach(time -> timeline.record(year(time)));
  }

  @Test
  void keepsTheLastYearsOnly() {
    play(IntStream.range(0, CityTimeline.MAX_YEARS + 2).toArray());

    assertThat(timeline.current().moments()).hasSize(CityTimeline.MAX_YEARS).startsWith(year(2));
  }

  @Test
  void keepsTheMomentBeforeTheFirstDisasterOfAStreak() {
    timeline.record(disaster(10));
    timeline.record(disaster(11));
    timeline.record(disaster(40));

    assertThat(timeline.current().moments()).containsExactly(disaster(10), disaster(40));
  }

  @Test
  void keepsTheLastDisastersOnly() {
    IntStream.range(0, CityTimeline.MAX_DISASTERS + 1)
        .forEach(i -> timeline.record(disaster(i * 100)));

    assertThat(timeline.current().moments())
        .hasSize(CityTimeline.MAX_DISASTERS)
        .startsWith(disaster(100));
  }

  @Test
  void goingBackStartsABranchThatEndsAtTheChosenMoment() {
    play(0, 48, 96);

    timeline.travelTo(timeline.current(), year(48), left(100));

    assertThat(timeline.current()).isEqualTo(new Branch(1, List.of(year(0), year(48))));
  }

  @Test
  void theLeftBranchKeepsWhereItWasLeft() {
    play(0, 48);

    timeline.travelTo(timeline.current(), year(0), left(100));

    assertThat(timeline.branches().getFirst().moments())
        .containsExactly(year(0), year(48), left(100));
  }

  @Test
  void takingUpALeftBranchContinuesItInsteadOfStartingAnother() {
    play(0, 48);
    timeline.travelTo(timeline.current(), year(0), left(100));

    timeline.travelTo(timeline.branches().getFirst(), left(100), left(30));

    assertThat(timeline.current()).isEqualTo(new Branch(0, List.of(year(0), year(48))));
  }

  @Test
  void aBranchTooManyDiscardsTheOldestOtherOne() {
    play(0, 48);

    IntStream.range(0, CityTimeline.MAX_BRANCHES)
        .forEach(i -> timeline.travelTo(timeline.current(), year(0), left(i)));

    assertThat(timeline.branches()).extracting(Branch::number).containsExactly(1, 2, 3);
  }

  @Test
  void theBranchJustLeftIsNotTheOneDiscarded() {
    play(0);
    timeline.travelTo(timeline.current(), year(0), left(1));
    timeline.travelTo(timeline.current(), year(0), left(2));
    timeline.travelTo(timeline.branches().getFirst(), left(1), left(3));

    timeline.travelTo(timeline.current(), year(0), left(4));

    assertThat(timeline.branches()).extracting(Branch::number).containsExactly(0, 2, 3);
  }

  @Test
  void aDiscardedBranchIsGone() {
    play(0);
    timeline.travelTo(timeline.current(), year(0), left(5));

    timeline.discard(timeline.branches().getFirst());

    assertThat(timeline.branches()).extracting(Branch::number).containsExactly(1);
  }
}
