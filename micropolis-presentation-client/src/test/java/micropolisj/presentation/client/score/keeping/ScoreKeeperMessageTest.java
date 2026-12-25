package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The results that a message of the city gives: the races and the scenarios. */
class ScoreKeeperMessageTest {

  @TempDir private Path folder;

  @ParameterizedTest
  @CsvSource({
    "POP_10K_REACHED,RACE_TO_10_000",
    "POP_50K_REACHED,RACE_TO_50_000",
    "POP_100K_REACHED,RACE_TO_100_000"
  })
  void entersTheWeeksSinceTheStartIntoTheRace(MicropolisMessage message, ScoreCategory race) {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 0).followed();
    city.setWeek(310);

    city.tell(message);

    assertThat(city.entries(race, "", /* aided= */ false))
        .extracting(ScoreEntry::value)
        .containsExactly(300);
  }

  @Test
  void entersARunWithAnAidOnTheBoardWithAids() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 0).followed();
    city.useAnAid();

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.entries(ScoreCategory.RACE_TO_10_000, "", /* aided= */ true)).hasSize(1);
  }

  @Test
  void entersAWonScenarioWithThePointsOfTheLastEvaluation() {
    FakeRunCity city = new FakeRunCity(folder).playingScenario(Scenario.TOKYO).followed();
    city.setPoints(4200);

    city.tell(MicropolisMessage.SCENARIO_WON);

    assertThat(city.entries(ScoreCategory.SCENARIO, "tokyo", /* aided= */ false))
        .extracting(ScoreEntry::value)
        .containsExactly(4200);
  }

  @Test
  void entersNothingForALostScenario() {
    FakeRunCity city = new FakeRunCity(folder).playingScenario(Scenario.TOKYO).followed();

    city.tell(MicropolisMessage.SCENARIO_LOST);

    assertThat(city.getEntered()).isEmpty();
  }

  @Test
  void entersNoRaceForAScenario() {
    FakeRunCity city = new FakeRunCity(folder).playingScenario(Scenario.TOKYO).followed();

    city.tell(MicropolisMessage.POP_100K_REACHED);

    assertThat(city.getEntered()).isEmpty();
  }
}
