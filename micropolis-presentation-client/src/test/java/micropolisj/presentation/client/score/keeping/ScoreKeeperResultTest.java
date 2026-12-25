package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.OptionalInt;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.ScoreFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the keeper answers about a result and what it writes. */
class ScoreKeeperResultTest {

  private static final ScoreBoard RACE =
      new ScoreBoard(ScoreCategory.RACE_TO_10_000, "", GameMode.MODERN, 1, /* aided= */ false);

  @TempDir private Path folder;

  private FakeRunCity city() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 0).followed();
    city.setWeek(110);
    return city;
  }

  private void anEarlierRunTookFiftyWeeks() throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(new ScoreEntry(1, RACE, 50, FakeRunCity.DAY, "Shelbyville", List.of()));
    new ScoreFile(folder, Clock.systemUTC()).write(scores);
  }

  @Test
  void tellsRankAndTheBestValueBefore() throws IOException {
    anEarlierRunTookFiftyWeeks();
    FakeRunCity city = city();

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.getEntered())
        .singleElement()
        .extracting(EnteredResult::rank, EnteredResult::bestBefore)
        .containsExactly(2, OptionalInt.of(50));
  }

  @Test
  void tellsThatTheFirstResultHadNothingBefore() {
    FakeRunCity city = city();

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.getEntered())
        .extracting(EnteredResult::bestBefore)
        .containsExactly(OptionalInt.empty());
  }

  @Test
  void tellsThatTheBestBeforeWasReachedByThisRunItself() {
    FakeRunCity city = city();
    city.tell(MicropolisMessage.POP_10K_REACHED);
    city.setWeek(100);

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.getEntered()).extracting(EnteredResult::ownBest).containsExactly(false, true);
  }

  @Test
  void tellsNothingForAResultThatIsNoBetter() {
    FakeRunCity city = city();
    city.tell(MicropolisMessage.POP_10K_REACHED);
    city.setWeek(200);

    city.tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(city.getEntered()).hasSize(1);
  }

  @Test
  void writesTheResultIntoTheFile() {
    city().tell(MicropolisMessage.POP_10K_REACHED);

    assertThat(new ScoreFile(folder, Clock.systemUTC()).read().entries(RACE)).hasSize(1);
  }
}
