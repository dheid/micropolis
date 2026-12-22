package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Routes on a street of 9 cells of cost 10 whose starts or goals are reached on foot. */
class WalkingRouteSearchTest {

  private static final int WIDTH = 9;

  private final RouteSearch routes = new RouteSearch(WIDTH, 1);

  /**
   * The goal at the end of the route from the start in the middle, given the walks of both ends.
   */
  private int goalAfterWalks(int walkInTheWest, int walkInTheEast) {
    Street street = new Street(walkInTheWest, walkInTheEast);
    int length = routes.search(OneStart.startAt(3, 0), street, WIDTH);
    return routes.routeX(length - 1);
  }

  /** The west is three cells away, the east five. */
  @Test
  void takesTheNearerGoalWithoutAWalk() {
    assertThat(goalAfterWalks(0, 0)).isZero();
  }

  @Test
  void goesOnToAGoalThatIsCheaperWithItsWalk() {
    assertThat(goalAfterWalks(3, 0)).isEqualTo(8);
  }

  @Test
  void takesTheNearerGoalWhereItsWalkIsShort() {
    assertThat(goalAfterWalks(1, 0)).isZero();
  }

  @Test
  void takesTheSmallerCellOfTwoGoalsOfTheSameCost() {
    assertThat(goalAfterWalks(2, 0)).isZero();
  }

  @Test
  void takesTheStartThatIsCheaperWithItsWalk() {
    RouteStarts starts = new RouteStarts(2);
    starts.add(2, 0, 6);
    starts.add(4, 0, 1);
    routes.search(starts, new Street(0, 0), WIDTH);

    assertThat(routes.routeX(0)).isEqualTo(4);
  }

  @Test
  void doesNotEndWithAWalkWhereItBegan() {
    RouteStarts starts = new RouteStarts(1);
    starts.add(0, 0, 1);

    assertThat(routes.search(starts, new Street(1, 0), WIDTH)).isEqualTo(WIDTH);
  }
}
