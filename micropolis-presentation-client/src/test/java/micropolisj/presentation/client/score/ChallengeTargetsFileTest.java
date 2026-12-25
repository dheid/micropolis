package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The targets of accepted challenges in the file of the highscores. */
class ChallengeTargetsFileTest {

  private static final ChallengeTarget TARGET =
      new ChallengeTarget(7, ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ true);

  @TempDir private Path folder;

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }

  private LocalScores written(LocalScores scores) throws IOException {
    file().write(scores);
    return file().read();
  }

  @Test
  void keepsATargetBesideTheResults() throws IOException {
    LocalScores scores = new LocalScores();
    scores.getChallenges().keep(TARGET);

    LocalScores read = written(scores);

    assertThat(read.getChallenges().targetOf(7)).contains(TARGET);
  }

  @Test
  void keepsTheTargetsInACopy() {
    LocalScores scores = new LocalScores();
    scores.getChallenges().keep(TARGET);

    assertThat(scores.copy().getChallenges().targetOf(7)).contains(TARGET);
  }

  @Test
  void keepsTheTargetsOfTheNewestRunsOnly() {
    ChallengeTargets targets = new LocalScores().getChallenges();
    LongStream.rangeClosed(1, 201)
        .forEach(run ->
            targets.keep(
                new ChallengeTarget(run, ScoreCategory.AFTER_10_YEARS, 1, /* told= */ false)));

    assertThat(targets.all()).hasSize(200).first().extracting(ChallengeTarget::runId).isEqualTo(2L);
  }

  @Test
  void keepsTheResultsOfAFileWithDamagedTargets() throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(ScoreSamples.entry(1, 500));
    file().write(scores);
    Path stored = folder.resolve("scores.json");
    String content = Files.readString(stored).strip();
    Files.writeString(
        stored,
        content.substring(0, content.lastIndexOf('}'))
            + ",\"challenges\":[{\"runId\":\"seven\"}]}");

    assertThat(file().read().entries(ScoreSamples.TEN_YEARS)).hasSize(1);
  }

  @Test
  void meetsAPointsTargetWithAsManyPoints() {
    assertThat(TARGET.isMetBy(9000)).isTrue();
  }

  @Test
  void meetsARaceTargetWithFewerWeeksOnly() {
    ChallengeTarget race =
        new ChallengeTarget(7, ScoreCategory.RACE_TO_10_000, 200, /* told= */ false);

    assertThat(new boolean[] {race.isMetBy(199), race.isMetBy(201)}).containsExactly(true, false);
  }
}
