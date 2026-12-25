package micropolisj.presentation.client.score.reading;

import com.google.common.io.ByteSource;
import java.time.Instant;

/** A copy of a file of the lists, as it was received, and when. */
record KeptFile(ByteSource file, Instant readAt) {}
