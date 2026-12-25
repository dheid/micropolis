package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.RUN_ID;
import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The row of a run that accepted a challenge. */
class BestCityWatchTargetTest {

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
  void showsThePointsThatAreMissing() {
    target(ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false);

    follow(run(Set.of(), 700));

    assertThat(city.getRow().line()).contains(new TargetPoints(8300));
  }

  @Test
  void showsTheWholeTargetBeforeTheFirstYear() {
    target(ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false);

    follow(run(Set.of()));

    assertThat(city.getRow().line()).contains(new TargetPoints(9000));
  }

  @Test
  void showsTheWeeksThatAreLeftInARace() {
    target(ScoreCategory.RACE_TO_10_000, 500, /* told= */ false);
    city.setWeek(120);

    follow(run(Set.of()));

    assertThat(city.getRow().line()).contains(new TargetWeeks(380));
  }

  @Test
  void showsNoTargetForARunWithAnAid() {
    target(ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false);

    follow(run(Set.of(RunAid.WENT_BACK), 700));

    assertThat(city.getRow().line()).isEmpty();
  }

  @Test
  void showsNoTargetInTheClassicMode() {
    target(ScoreCategory.AFTER_10_YEARS, 9000, /* told= */ false);
    city.setMode(GameMode.CLASSIC);

    follow(run(Set.of(), 700));

    assertThat(city.getRow().line()).isEmpty();
  }
}
