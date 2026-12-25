package micropolisj.presentation.client.score.keeping;

import com.google.common.io.ByteSource;
import org.jspecify.annotations.Nullable;

/**
 * What was kept of the run of a result at the moment it was reached.
 *
 * @param logClosed whether the moves could no longer be replayed then
 * @param moves the record as the server takes it, absent if none was kept
 */
public record KeptRecord(boolean logClosed, @Nullable ByteSource moves) {}
