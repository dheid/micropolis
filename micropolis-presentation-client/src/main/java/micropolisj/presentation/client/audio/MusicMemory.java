package micropolisj.presentation.client.audio;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps what the choice of the next piece needs to know about the pieces before it. Each is kept
 * once, however long ago it was heard, so that those that play in turn go on where they were.
 */
final class MusicMemory {
  private static final int FIRST_UNBROKEN_LIMIT = 2;

  private final List<PlayedPiece> pieces = new ArrayList<>();
  private int unbroken;
  private int unbrokenLimit = FIRST_UNBROKEN_LIMIT;

  void ended(String piece, Instant at) {
    pieces.removeIf(each -> each.name().equals(piece));
    pieces.add(new PlayedPiece(piece, at));
    unbroken++;
  }

  /** A silence is over; the next one is due after {@code limit} pieces. */
  void rested(int limit) {
    unbroken = 0;
    unbrokenLimit = limit;
  }

  MusicHistory history() {
    return new MusicHistory(pieces, unbroken, unbrokenLimit);
  }
}
