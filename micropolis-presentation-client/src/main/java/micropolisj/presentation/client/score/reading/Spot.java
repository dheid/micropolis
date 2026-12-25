package micropolisj.presentation.client.score.reading;

/**
 * Where the own result is among the entries.
 *
 * @param value the points or weeks
 * @param place the best rank among equal values
 * @param position the rank of its row, or the rank it would take
 * @param listed whether it is an entry
 */
record Spot(int value, int place, int position, boolean listed) {}
