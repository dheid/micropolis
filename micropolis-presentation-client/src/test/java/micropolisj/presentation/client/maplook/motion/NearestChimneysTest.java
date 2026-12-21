package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Which chimneys are kept when there are more than room. */
class NearestChimneysTest {
  private static final int ROOM = 3;

  private final NearestChimneys nearest = new NearestChimneys(ROOM);

  @Test
  void keepsAllChimneysThatFit() {
    nearest.startAt(0, 0);
    nearest.offer(2, 0);
    nearest.offer(1, 0);

    assertThat(columns()).containsExactly(1, 2);
  }

  @Test
  void keepsTheNearestChimneysInOrder() {
    nearest.startAt(0, 0);
    for (int column : new int[] {9, 4, 7, 1, 8, 2, 6}) {
      nearest.offer(column, 0);
    }

    assertThat(columns()).containsExactly(1, 2, 4);
  }

  @Test
  void measuresFromTheStartingPointInBothDirections() {
    nearest.startAt(5, 5);
    nearest.offer(5, 9);
    nearest.offer(7, 5);

    assertThat(IntStream.range(0, nearest.getSize()).map(nearest::tileY).toArray())
        .containsExactly(5, 9);
  }

  @Test
  void forgetsTheChimneysOfAnEarlierScan() {
    nearest.startAt(0, 0);
    nearest.offer(1, 0);

    nearest.startAt(0, 0);

    assertThat(nearest.getSize()).isZero();
  }

  private int[] columns() {
    return IntStream.range(0, nearest.getSize()).map(nearest::tileX).toArray();
  }
}
