package micropolisj.presentation.client.query;

/**
 * Where the answer of a query comes from, for a view that wants to tell the place under a cursor.
 */
@FunctionalInterface
public interface ZoneAnswers {

  /** What a query finds at the tile in column {@code x} and row {@code y}. */
  ZoneAnswer answerAt(int x, int y);
}
