package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.RUN_ID;
import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.presentation.client.bestcity.Lead;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** When the row of a challenge gives way to the comparison with the best city again. */
class BestCityWatchAfterTargetTest {

  private final WatchedSectors city = new WatchedSectors();

  @BeforeEach
  void keepARival() {
    city.getScores().add(rival(1, 100, 200, 300));
  }

  private void target(ScoreCategory category, int target, boolean told) {
    city.getScores().getChallenges().keep(new ChallengeTarget(RUN_ID, category, target, told));
  }

  private void follow(RunState played) {
    city.setRun(played);
    city.follow();
  }

  private static RunState run(Set<RunAid> aids, Integer... points) {
    return RivalFixtures.run(RunStart.CHALLENGE, List.of(points), aids);
  }

  @Test
  void comparesWithTheBestCityOnceTheYearsAreOver() {
    target(ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false);
    city.getScores().add(rival(2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 9000));

    follow(run(Set.of(), 1, 1, 1, 1, 1, 1, 1, 1, 1, 5));

    assertThat(city.getRow().line()).contains(new Lead(-8995));
  }

  @Test
  void comparesWithTheBestCityOnceTheTargetWeekHasPassed() {
    target(ScoreCategory.RACE_TO_10_000, 100, /* told= */ false);
    city.setWeek(101);

    follow(run(Set.of(), 700));

    assertThat(city.getRow().line()).contains(new Lead(600));
  }

  @Test
  void comparesWithTheBestCityOnceTheTargetWasReached() {
    target(ScoreCategory.RACE_TO_10_000, 500, /* told= */ true);

    follow(run(Set.of(), 700));

    assertThat(city.getRow().line()).contains(new Lead(600));
  }

  @Test
  void comparesARunOnANewMapWithAChallengeRun() {
    follow(run(Set.of(), 700));

    assertThat(city.getRow().line()).contains(new Lead(600));
  }
}
