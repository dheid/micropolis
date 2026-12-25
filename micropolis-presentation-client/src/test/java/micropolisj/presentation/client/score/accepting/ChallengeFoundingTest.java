package micropolisj.presentation.client.score.accepting;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import micropolisj.presentation.client.score.challenge.ChallengeCodeException;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A code entered in another game gives the city that the result came from. */
class ChallengeFoundingTest {

  @TempDir private Path folder;

  private final List<City> played = new ArrayList<>();

  private static City original() {
    List<City> founded = new ArrayList<>();
    new GeneratedMaps(
            () -> new City(new Random(1)),
            () -> GameMode.CLASSIC,
            (city, name) -> founded.add(city),
            () -> 1234L)
        .get()
        .play()
        .accept(2);
    return founded.getFirst();
  }

  private City accepted() throws ChallengeCodeException {
    RunState run = original().getRun().getState().orElseThrow();
    String sent =
        ChallengeCode.fromRun(run, /* aided= */ false, ScoreCategory.AFTER_10_YEARS, 9000)
            .orElseThrow()
            .write();
    ChallengeCode code = ChallengeCode.read(sent);
    offer().accept(code).map().map().play().accept(0);
    return played.getFirst();
  }

  private KeptScores scores() {
    return new KeptScores(folder, Clock.systemUTC(), Runnable::run);
  }

  private ChallengeOffer offer() {
    return new FixedMapOffers(Clock.systemUTC(), scores(), Runnable::run)
        .challenge(() -> new City(new Random(2)), (city, name) -> played.add(city), () -> 8L);
  }

  private static List<Character> tiles(City city) {
    CityMap map = city.getCityMap();
    List<Character> tiles = new ArrayList<>();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        tiles.add(map.getTile(x, y));
      }
    }
    return tiles;
  }

  @Test
  void foundsTheSameMap() throws ChallengeCodeException {
    assertThat(tiles(accepted())).isEqualTo(tiles(original()));
  }

  @Test
  void beginsAChallengeRunWithTheLevelModeAndRulesOfTheResult() throws ChallengeCodeException {
    RunState source = original().getRun().getState().orElseThrow();

    assertThat(accepted().getRun().getState().orElseThrow())
        .extracting(
            RunState::id,
            RunState::start,
            RunState::seed,
            RunState::level,
            RunState::mode,
            RunState::rules)
        .containsExactly(
            8L, RunStart.CHALLENGE, source.seed(), source.level(), source.mode(), source.rules());
  }

  @Test
  void keepsTheTargetOfTheRunOverARestart() throws ChallengeCodeException {
    accepted();

    assertThat(scores().list().getChallenges().targetOf(8))
        .contains(new ChallengeTarget(8, ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false));
  }
}
