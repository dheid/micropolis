package micropolisj.presentation.client.music;

import java.time.Instant;

/** A piece that was heard, and when it ended. */
record PlayedPiece(String name, Instant endedAt) {}
