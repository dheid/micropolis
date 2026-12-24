package micropolisj.presentation.client.music;

import java.time.Duration;

/** The piece to play next, and the silence before it. */
record NextPiece(String name, Duration silence) {}
