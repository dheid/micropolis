package micropolisj.presentation.client.query;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityMap;

/**
 * Shows the card of a query and does what else the queried place calls for: in the modern mode the
 * city hall is where the player asks how the city is doing, so it opens the evaluation.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class QueryTarget {
  // the tiles of the 3x3 building around its center tile, in the order of the tile set
  private static final int REACH = 4;

  private final Supplier<CityMap> map;
  private final BooleanSupplier cityHalls;
  private final ZoneAnswers answers;
  private final ZoneQueryBoard board;
  private final Runnable showEvaluation;

  /** Whether a query on {@code tile} opens the evaluation, with the rule of the city halls. */
  public static boolean opensEvaluation(int tile, boolean ruleOn) {
    return ruleOn
        && tile >= TileConstants.CITY_HALL - REACH
        && tile <= TileConstants.CITY_HALL + REACH;
  }

  /** Answers the query of the tile in column {@code x} and row {@code y}. */
  public void queried(int x, int y) {
    ZoneAnswer answer = answers.answerAt(x, y);
    if (opensEvaluation(map.get().getTile(x, y), cityHalls.getAsBoolean())) {
      showEvaluation.run();
      answer = answer.withEvaluationOpened();
    }
    board.show(answer);
  }
}
