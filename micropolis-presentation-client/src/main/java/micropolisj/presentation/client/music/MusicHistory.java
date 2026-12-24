package micropolisj.presentation.client.music;

import java.util.List;
import java.util.Optional;

/**
 * What was heard before.
 *
 * @param pieces the pieces heard since the game started, each once, the latest last
 */
record MusicHistory(List<PlayedPiece> pieces) {
  MusicHistory {
    pieces = List.copyOf(pieces);
  }

  /** The piece heard last, or none if none was heard yet. */
  Optional<PlayedPiece> latest() {
    return pieces.isEmpty() ? Optional.empty() : Optional.of(pieces.getLast());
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
