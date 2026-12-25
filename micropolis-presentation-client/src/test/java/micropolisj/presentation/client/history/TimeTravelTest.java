package micropolisj.presentation.client.history;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.PlayerMove;
import org.junit.jupiter.api.Test;

class TimeTravelTest {

  private static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  private final City city = new City(new Random(1));
  private final List<PlayerMove> noted = new ArrayList<>();
  private final TimeTravel travel =
      new TimeTravel(
          city.getStorage().getCheckpoints(),
          city.getSimulation().time(),
          city.getPopulation(),
          noted::add);

  private void play(int frames) {
    for (int i = 0; i < frames; i++) {
      city.getSimulation().step().animate();
      travel.stepped();
    }
  }

  private int[] years() {
    return travel.getTimeline().current().moments().stream()
        .mapToInt(moment -> moment.cityTime() / 48)
        .toArray();
  }

  @Test
  void keepsAMomentForEveryNewYear() {
    play(2 * FRAMES_PER_YEAR);

    assertThat(years()).containsExactly(0, 1, 2);
  }

  @Test
  void keepsAMomentBeforeADisaster() {
    play(1);

    travel.disasterStarting();

    assertThat(travel.getTimeline().current().moments())
        .extracting(Moment::kind)
        .containsExactly(MomentKind.YEAR, MomentKind.BEFORE_DISASTER);
  }

  @Test
  void notesEveryCaptureOfThePlayedCity() {
    play(1);

    travel.disasterStarting();

    assertThat(noted).containsExactly(new CaptureMove(), new DisasterCaptureMove());
  }

  @Test
  void bringsTheCityBackToTheChosenMoment() {
    play(2 * FRAMES_PER_YEAR);
    Moment chosen = travel.getTimeline().current().moments().get(1);

    travel.travelTo(travel.getTimeline().current(), chosen);

    assertThat(city.getSimulation().time().getCityTime()).isEqualTo(chosen.cityTime());
  }

  @Test
  void keepsNoSecondMomentOfAYearThatIsAlreadyKept() {
    play(1);
    TimeTravel reopened =
        new TimeTravel(
            city.getStorage().getCheckpoints(),
            city.getSimulation().time(),
            city.getPopulation(),
            noted::add,
            travel.getTimeline());

    reopened.stepped();

    assertThat(reopened.getTimeline().current().moments()).hasSize(1);
  }

  @Test
  void recordsTheYearsOfTheNewBranchAgain() {
    play(2 * FRAMES_PER_YEAR);
    travel.travelTo(
        travel.getTimeline().current(), travel.getTimeline().current().moments().getFirst());

    play(FRAMES_PER_YEAR);

    assertThat(years()).containsExactly(0, 1);
  }
}
