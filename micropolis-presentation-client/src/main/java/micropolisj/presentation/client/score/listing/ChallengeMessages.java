package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import micropolisj.presentation.client.score.standing.StandingTexts;

/** The messages that challenge a friend. */
final class ChallengeMessages {

  private ChallengeMessages() {}

  /**
   * The text to send to a friend: a sentence with the result and its category, and the code; empty
   * for a result that a friend cannot play.
   */
  static Optional<String> challenging(ScoreEntry entry) {
    ScoreBoard board = entry.board();
    return ChallengeCode.fromResult(entry)
        .map(code ->
            HighscoreLabels.text(
                "highscore.challenge.message",
                HighscoreLabels.category(board),
                StandingTexts.value(entry.value(), board.category()),
                code.write()));
  }
}
