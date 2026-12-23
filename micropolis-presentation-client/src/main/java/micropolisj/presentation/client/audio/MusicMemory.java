package micropolisj.presentation.client.audio;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Keeps what the choice of the next piece needs to know about the pieces before it. */
final class MusicMemory {
  /** The last pieces are left out of the next choice, however long ago they were heard. */
  private static final int ALWAYS_KEPT = 2;

  private final List<PlayedPiece> pieces = new ArrayList<>();
  private int unbroken;
  private int unbrokenLimit = ALWAYS_KEPT;

  void ended(String piece, Instant at) {
    pieces.removeIf(each -> each.name().equals(piece));
    pieces.add(new PlayedPiece(piece, at));
    Instant forgotten = at.minus(MusicSelection.REPEAT_WINDOW);
    while (pieces.size() > ALWAYS_KEPT && pieces.getFirst().endedAt().isBefore(forgotten)) {
      pieces.removeFirst();
    }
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
