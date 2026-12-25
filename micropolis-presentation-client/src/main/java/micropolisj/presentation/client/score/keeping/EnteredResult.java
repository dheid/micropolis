package micropolisj.presentation.client.score.keeping;

import java.util.OptionalInt;
import micropolisj.presentation.client.score.ScoreEntry;

/**
 * A result that just entered the list.
 *
 * @param entry the result
 * @param rank its place on its board, 1 for the best
 * @param bestBefore the best value of the board before, empty for the first result
 * @param ownBest whether the best value before was one that this run reached earlier
 */
public record EnteredResult(ScoreEntry entry, int rank, OptionalInt bestBefore, boolean ownBest) {}
