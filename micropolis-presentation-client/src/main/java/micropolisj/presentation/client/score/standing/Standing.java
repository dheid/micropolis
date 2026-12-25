package micropolisj.presentation.client.score.standing;

/**
 * What a result means among others.
 *
 * @param rank the place, 1 is the first; equal values share it
 * @param count how many results there are, this one included
 * @param nextRank the place of the next better result, 0 for the first
 * @param toNext the points or weeks that are missing to be better than that place, 0 for the first
 * @param share the percentage of the other results that are worse, rounded down
 * @param best whether no result is better
 */
public record Standing(int rank, int count, int nextRank, int toNext, int share, boolean best) {}
