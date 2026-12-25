package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;

/** A code in the middle of a message of a friend. */
class ChallengeMessageTest {

  private static final String PROBLEM = "problem";

  private static final ChallengeCode CODE =
      new ChallengeCode(42, 1, GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, 9000);

  @Test
  void findsTheCodeInAWholeMessage() throws ChallengeCodeException {
    String message = "My result: 9,000 points.\nCan you beat it? Code: " + CODE.write() + ".";

    assertThat(ChallengeCode.readMessage(message)).isEqualTo(CODE);
  }

  @Test
  void readsACodeTypedWithSpaces() throws ChallengeCodeException {
    String typed = "  " + CODE.write().toLowerCase(Locale.ROOT).replace('-', ' ');

    assertThat(ChallengeCode.readMessage(typed)).isEqualTo(CODE);
  }

  @Test
  void reportsATypingMistakeInTheCodeOfAMessage() {
    String code = CODE.write();
    String wrong = code.substring(0, code.length() - 1);

    assertThatThrownBy(() -> ChallengeCode.readMessage("Code: " + wrong + " - good luck!"))
        .extracting(PROBLEM)
        .isEqualTo(ChallengeCodeProblem.TYPING_MISTAKE);
  }

  @Test
  void findsTheCodeAtTheStartOfAMessage() throws ChallengeCodeException {
    assertThat(ChallengeCode.readMessage(CODE.write() + ". Can you beat it?")).isEqualTo(CODE);
  }

  @Test
  void reportsATypingMistakeInACodeThatStartsAMessage() {
    String code = CODE.write();
    String wrong = code.substring(0, code.length() - 1);

    assertThatThrownBy(() -> ChallengeCode.readMessage(wrong + " - can you beat it?"))
        .extracting(PROBLEM)
        .isEqualTo(ChallengeCodeProblem.TYPING_MISTAKE);
  }

  @Test
  void reportsANewerGameForACodeThatStartsAMessage() {
    assertThatThrownBy(() -> ChallengeCode.readMessage("MPC2-00000. Can you beat it?"))
        .extracting(PROBLEM)
        .isEqualTo(ChallengeCodeProblem.NEWER_GAME);
  }

  @Test
  void refusesAMessageWithoutACode() {
    assertThatThrownBy(() -> ChallengeCode.readMessage("Hello there"))
        .extracting(PROBLEM)
        .isEqualTo(ChallengeCodeProblem.NOT_A_CODE);
  }
}
