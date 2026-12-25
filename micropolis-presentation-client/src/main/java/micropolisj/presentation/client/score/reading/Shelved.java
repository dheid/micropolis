package micropolisj.presentation.client.score.reading;

import java.time.Instant;
import micropolisj.presentation.client.score.online.ListContent;
import org.jspecify.annotations.Nullable;

/**
 * What the game has of a file of a list.
 *
 * @param content the newest sound content it has, {@code null} if none
 * @param readAt when that was read, {@code null} if nothing is known
 * @param problem why it is not the newest, {@code null} if nothing went wrong
 * @param missing the server has no such file
 * @param due whether it has to be asked for, as it was not this time
 */
record Shelved<T extends ListContent>(
    @Nullable T content,
    @Nullable Instant readAt,
    @Nullable ListProblem problem,
    boolean missing,
    boolean due) {}
