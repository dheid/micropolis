package micropolisj.presentation.client.score.reading;

import org.jspecify.annotations.Nullable;

/**
 * Where the result of the player stands in a list.
 *
 * @param value the points or weeks
 * @param place the best rank among equal values, or the place the value would take; {@code null}
 *     while the page that tells it is missing
 * @param count the entries that the place counts, the own result among them
 * @param topPercent the result is among the best so many percent; {@code null} for a list of fewer
 *     than 20 entries
 * @param toNext what is missing to be better than the next better entry; {@code null} for the first
 *     place or if that entry is not known
 * @param listed whether one of its publications is among the loaded rows; it says nothing about a
 *     result that was published and is not in this span or group
 */
public record OwnStanding(
    int value,
    @Nullable Integer place,
    int count,
    @Nullable Integer topPercent,
    @Nullable Integer toNext,
    boolean listed) {}
