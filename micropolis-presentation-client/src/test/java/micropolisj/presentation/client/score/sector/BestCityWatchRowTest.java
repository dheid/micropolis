package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.bestcity.Lead;
import org.junit.jupiter.api.Test;

/** The row that says how the city compares with the best one of its age. */
class BestCityWatchRowTest {

  private final WatchedSectors city = new WatchedSectors();

  @Test
  void showsTheLeadOfTheCityItStartsToFollow() {
    city.getScores().add(rival(1, 100, 200));

    city.followed(100, 300);

    assertThat(city.getRow().lead()).contains(new Lead(100));
  }

  @Test
  void followsTheYearsAsTheyClose() {
    city.getScores().add(rival(1, 100, 200));

    city.followed(100).close(50);

    assertThat(city.getRow().lead()).contains(new Lead(-150));
  }

  @Test
  void showsNoRowPastTheEndOfTheBestCourse() {
    city.getScores().add(rival(1, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

    city.followed(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11).close(12);

    assertThat(city.getRow().lead()).isEmpty();
  }

  @Test
  void showsNoRowInTheClassicModeOnceTheCitySwitches() {
    city.getScores().add(rival(1, 100));
    city.followed(100);
    city.setMode(GameMode.CLASSIC);

    city.changeOptions();

    assertThat(city.getRow().lead()).isEmpty();
  }

  @Test
  void showsNoRowForACityWithoutARun() {
    city.getScores().add(rival(1, 100));

    city.follow();

    assertThat(city.getRow().lead()).isEmpty();
  }

  @Test
  void dropsTheRowOfTheCityBefore() {
    city.getScores().add(rival(1, 100));
    city.followed(100);

    new BestCityWatchRowTest().city.follow();
    city.followed();

    assertThat(city.getRow().lead()).isEmpty();
  }
}
