package micropolisj.presentation.client.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.goal.CityGoal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** What the dialog of the goals offers. */
class GoalChoicesTest {
  private final City city = new City(new Random(1));
  private final GoalBoard board =
      new GoalBoard(city.getSettings(), Optional::empty, city.getCityEvents());

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void offersEveryGoal() {
    assertThat(board.choices()).extracting(GoalChoice::goal).containsExactly(CityGoal.values());
  }

  @Test
  void marksOnlyTheChosenGoals() {
    city.getSettings().getGoals().choose(CityGoal.RECOVERY);

    assertThat(board.choices())
        .filteredOn(GoalChoice::chosen)
        .extracting(GoalChoice::name)
        .containsExactly("Comeback");
  }

  @Test
  void saysWithItsNumbersWhatAGoalTakes() {
    assertThat(board.choices())
        .extracting(GoalChoice::condition)
        .containsExactly(
            "At least 95% of the zones have power, 5 years in a row, in a city of 30 zones or"
                + " more.",
            "At least 50,000 residents live in the city.",
            "The city spends no more than it earns, 10 years in a row, with at least 2,000"
                + " residents.",
            "The city has at least $100,000 and no debt.",
            "A city of at least 2,000 residents loses 20% of them or more and grows back to its"
                + " old size.");
  }
}
