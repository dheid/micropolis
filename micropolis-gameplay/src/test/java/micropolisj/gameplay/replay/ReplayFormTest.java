package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.run.RunStart;
import org.junit.jupiter.api.Test;

class ReplayFormTest {

  private static byte[] formOfAYear(CityGoal... goals) {
    City city = new City(new Random(5));
    for (CityGoal goal : goals) {
      city.getSettings().getGoals().choose(goal);
    }
    for (int i = 0; i < 1600; i++) {
      city.getSimulation().step().animate();
    }
    return ReplayForm.bytesOf(city);
  }

  @Test
  void showsNoGoals() {
    assertThat(formOfAYear(CityGoal.BIG_CITY)).isEqualTo(formOfAYear());
  }

  @Test
  void showsNoRun() {
    City city = new City(new Random(5));
    byte[] withoutRun = ReplayForm.bytesOf(city);

    RunFoundings.begin(city, RunStart.NEW_MAP, 5, 17);

    assertThat(ReplayForm.bytesOf(city)).isEqualTo(withoutRun);
  }
}
