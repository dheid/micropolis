package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.CloseReason;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class MoveRecorderTest {

  private final RecordedTown town = new RecordedTown().levelled();
  private final MoveRecorder recorder = town.getRecorder();

  @Test
  void aFoundedCityStartsWithAnEmptyLog() {
    town.followed();

    assertThat(town.logged()).isEmpty();
  }

  @Test
  void aCityWithoutARunHasNoLog() {
    RecordedTown.follow(recorder, new City(new Random(1)));

    assertThat(recorder.getLog()).isEmpty();
  }

  @Test
  void theLogOfARunFromAFileIsClosed() {
    City city = town.getCity();
    city.getRun().setState(city.getRun().getState().orElseThrow());

    town.followed();

    assertThat(recorder.getLog().orElseThrow().getCloseReason())
        .contains(CloseReason.UNKNOWN_CHANGE);
  }

  @Test
  void theSameCityShownAgainKeepsItsMoves() {
    town.followed().use(MicropolisTool.ROADS, 10, 10);

    town.followed();

    assertThat(town.logged()).hasSize(1);
  }

  @Test
  void anotherCityStartsWithAnEmptyLog() {
    town.followed().use(MicropolisTool.ROADS, 10, 10);

    RecordedTown.follow(recorder, RecordedTown.founded());

    assertThat(town.logged()).isEmpty();
  }

  @Test
  void aReplacedCityIsReleased() {
    MoveRecorder watching = new MoveRecorder();
    ReleaseProbe first = followedAndReplaced(watching);

    assertThat(first.isReleased()).isTrue();
  }

  private static ReleaseProbe followedAndReplaced(MoveRecorder watching) {
    City city = RecordedTown.founded();
    RecordedTown.follow(watching, city);
    RecordedTown.follow(watching, RecordedTown.founded());
    // what the recorder holds of a city
    return new ReleaseProbe(city.getCityEvents());
  }
}
