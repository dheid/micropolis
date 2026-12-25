package micropolisj.presentation.client.score.accepting;

import java.util.Optional;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import micropolisj.presentation.client.score.challenge.ChallengeCodeException;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * What became of a text that the player entered.
 *
 * @param code the challenge, empty if the text was refused
 * @param refusal why it was refused, in words; empty for a challenge
 */
public record ChallengeReading(Optional<ChallengeCode> code, String refusal) {

  /** Reads what the player entered, which may be a whole message of a friend. */
  public static ChallengeReading ofText(String entered) {
    try {
      return new ChallengeReading(Optional.of(ChallengeCode.readMessage(entered)), "");
    } catch (ChallengeCodeException e) {
      String key =
          switch (e.getProblem()) {
            case TYPING_MISTAKE -> "highscore.challenge.enter.typo";
            case NEWER_GAME -> "highscore.challenge.enter.newer";
            case NOT_A_CODE -> "highscore.challenge.enter.none";
          };
      return new ChallengeReading(Optional.empty(), GuiStrings.STRINGS.getString(key));
    }
  }
}
