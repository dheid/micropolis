package micropolisj.presentation.client.score.reading;

import micropolisj.presentation.client.score.online.ListRow;
import org.jspecify.annotations.Nullable;

/**
 * A row of a shown list.
 *
 * @param kind what the row is
 * @param rank the rank to show, which equal values share; {@code null} for a gap and for an own
 *     result that is not in the list
 * @param entry the entry of the list, {@code null} for a gap and for an own result that is not in
 *     the list, whose value is in {@link OwnStanding}
 */
public record OnlineRow(RowKind kind, @Nullable Integer rank, @Nullable ListRow entry) {}
