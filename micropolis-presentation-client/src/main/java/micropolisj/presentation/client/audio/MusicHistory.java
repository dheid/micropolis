package micropolisj.presentation.client.audio;

import java.util.List;

/**
 * What was heard before.
 *
 * @param pieces the pieces heard lately, the latest last
 * @param unbroken how many pieces have ended since the last silence
 * @param unbrokenLimit after how many of them a silence is due
 */
record MusicHistory(List<PlayedPiece> pieces, int unbroken, int unbrokenLimit) {
  MusicHistory {
    pieces = List.copyOf(pieces);
  }
}
