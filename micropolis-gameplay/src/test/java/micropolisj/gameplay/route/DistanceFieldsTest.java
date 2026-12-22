package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DistanceFieldsTest {

  private static final int NO_WAY = RemainingCosts.UNREACHABLE;

  private static int[] fieldOf(int width, int[]... rows) {
    int[] field = new int[width * rows.length];
    new DistanceFields(width, rows.length).fill(field, new ArrayRouteGrid(rows));
    return field;
  }

  @Test
  void countsTheCostOfTheCellsUpToTheGoalInACorridor() {
    assertThat(fieldOf(4, new int[] {1, 2, 3, -4})).containsExactly(9, 7, 4, 0);
  }

  @Test
  void measuresToTheNearerOfTwoGoals() {
    assertThat(fieldOf(5, new int[] {-1, 1, 1, 1, -1})).containsExactly(0, 1, 2, 1, 0);
  }

  @Test
  void goesAroundAnObstacle() {
    assertThat(fieldOf(3, new int[] {1, 0, -1}, new int[] {1, 1, 1}))
        .containsExactly(4, NO_WAY, 0, 3, 2, 1);
  }

  @Test
  void findsNoWayFromACellCutOff() {
    assertThat(fieldOf(3, new int[] {1, 0, -1})).containsExactly(NO_WAY, NO_WAY, 0);
  }

  @Test
  void prefersTheWayAroundADearCell() {
    assertThat(fieldOf(3, new int[] {10, 40, -10}, new int[] {10, 10, 10}))
        .containsExactly(40, 10, 0, 30, 20, 10);
  }

  @Test
  void forgetsAnEarlierField() {
    DistanceFields fields = new DistanceFields(3, 1);
    int[] field = new int[3];
    fields.fill(field, new ArrayRouteGrid(new int[] {-1, 1, 1}));

    fields.fill(field, new ArrayRouteGrid(new int[] {1, 1, -1}));

    assertThat(field).containsExactly(2, 1, 0);
  }

  @Test
  void rejectsACellTooDearForTheBuckets() {
    assertThatThrownBy(() -> fieldOf(2, new int[] {64, -1}))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("too dear");
  }
}
