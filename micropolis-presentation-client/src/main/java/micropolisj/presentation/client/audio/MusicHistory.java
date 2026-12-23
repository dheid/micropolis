package micropolisj.presentation.client.audio;

import java.util.List;
import java.util.Optional;

/**
 * What was heard before.
 *
 * @param pieces the pieces heard since the game started, each once, the latest last
 * @param unbroken how many pieces have ended since the last silence
 * @param unbrokenLimit after how many of them a silence is due
 */
record MusicHistory(List<PlayedPiece> pieces, int unbroken, int unbrokenLimit) {
  MusicHistory {
    pieces = List.copyOf(pieces);
  }

  /** The one of these after the one that was heard last, or the first of them. */
  Optional<String> nextInTurn(List<String> turn) {
    if (turn.isEmpty()) {
      return Optional.empty();
    }
    int last =
        pieces.stream()
            .map(PlayedPiece::name)
            .filter(turn::contains)
            .reduce((earlier, later) -> later)
            .map(turn::indexOf)
            .orElse(-1);
    return Optional.of(turn.get((last + 1) % turn.size()));
  }
}
