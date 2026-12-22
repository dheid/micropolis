package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RouteSearchStepLimitTest {

  private static final RouteGrid DEAR_SHORTCUT =
      new ArrayRouteGrid(new int[] {1, 9, -1}, new int[] {1, 1, 1});

  @Test
  void takesTheCostlierWayWhenTheCheaperOneHasTooManySteps() {
    assertThat(new RouteSearch(3, 2).search(OneStart.startAt(0, 0), DEAR_SHORTCUT, 2)).isEqualTo(3);
  }

  @Test
  void takesTheCheaperWayWithEnoughSteps() {
    assertThat(new RouteSearch(3, 2).search(OneStart.startAt(0, 0), DEAR_SHORTCUT, 4)).isEqualTo(5);
  }

  @Test
  void findsNoGoalBeyondTheMaximumSteps() {
    assertThat(new RouteSearch(3, 2).search(OneStart.startAt(0, 0), DEAR_SHORTCUT, 1)).isZero();
  }
}
