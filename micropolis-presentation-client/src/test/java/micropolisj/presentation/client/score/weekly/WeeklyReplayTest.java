package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.presentation.client.score.recording.MoveRecorder;
import org.junit.jupiter.api.Test;

class WeeklyReplayTest {

  private static final int SOME_WEEKS = 3000;

  @Test
  void theNotedMovesGiveTheSameCity() throws ReplayException {
    List<City> played = new ArrayList<>();
    new WeeklyCities(() -> new City(new Random(5)), (city, name) -> played.add(city), () -> 8L)
        .map(WeeklyMap.onDay(LocalDate.of(2026, 12, 25)))
        .play()
        .accept(0);
    City city = played.getFirst();
    MoveRecorder recorder = new MoveRecorder();
    recorder.follow(
        city.getCityEvents(),
        city.getRun(),
        city.getSettings(),
        city.getSimulation().time(),
        city.getEvaluation().getScenario());
    run(city);
    // the player may switch the disasters on, and the run goes on
    city.getSettings().toggleDisasters();
    run(city);

    ReplayResult replayed =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .replay(recorder.getRecord().orElseThrow(), () -> false);

    assertThat(replayed.citySha256()).isEqualTo(ReplayForm.sha256Of(city));
  }

  private static void run(City city) {
    for (int frame = 0; frame < SOME_WEEKS; frame++) {
      city.getSimulation().step().animate();
    }
  }
}
