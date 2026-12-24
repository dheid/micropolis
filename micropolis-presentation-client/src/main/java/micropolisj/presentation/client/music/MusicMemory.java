package micropolisj.presentation.client.music;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps what the choice of the next piece needs to know about the pieces before it. Each is kept
 * once, however long ago it was heard, so that those that play in turn go on where they were.
 */
final class MusicMemory {

  private final List<PlayedPiece> pieces = new ArrayList<>();

  void ended(String piece, Instant at) {
    pieces.removeIf(each -> each.name().equals(piece));
    pieces.add(new PlayedPiece(piece, at));
  }

  MusicHistory history() {
    return new MusicHistory(pieces);
  }
}
