package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Which tiles of a query open the evaluation. */
class QueryTargetTest {
  private static final int FIRST = TileConstants.CITY_HALL - 4;
  private static final int LAST = TileConstants.CITY_HALL + 4;

  @Test
  void opensOnEveryTileOfACityHall() {
    assertThat(IntStream.rangeClosed(FIRST, LAST).boxed())
        .allMatch(tile -> QueryTarget.opensEvaluation(tile, /* ruleOn= */ true));
  }

  @Test
  void leavesTheTilesBesideTheCityHallAlone() {
    assertThat(IntStream.of(FIRST - 1, LAST + 1, TileConstants.DIRT).boxed())
        .noneMatch(tile -> QueryTarget.opensEvaluation(tile, /* ruleOn= */ true));
  }

  @Test
  void neverOpensWithoutTheRule() {
    assertThat(IntStream.rangeClosed(FIRST, LAST).boxed())
        .noneMatch(tile -> QueryTarget.opensEvaluation(tile, /* ruleOn= */ false));
  }
}
