package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.CheckedBase32;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChallengeCodeRefusalTest {

  private static final String CODE =
      new ChallengeCode(99, 1, GameMode.MODERN, ScoreCategory.RACE_TO_10_000, 4321).write();

  private static ChallengeCodeProblem problemOf(String text) {
    return catchThrowableOfType(ChallengeCodeException.class, () -> ChallengeCode.read(text))
        .getProblem();
  }

  private static String codeOf(int level, int mode, int category, int target) {
    byte[] data =
        ByteBuffer.allocate(15)
            .putLong(5)
            .put((byte) level)
            .put((byte) mode)
            .put((byte) category)
            .putInt(target)
            .array();
    return "MPC1-" + CheckedBase32.write(data);
  }

  @Test
  void refusesOneChangedCharacterInEveryOfAThousandTrials() {
    String characters = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ- !";
    Random random = new Random(1585);
    List<String> changed = new ArrayList<>();
    while (changed.size() < 1000) {
      int position = random.nextInt(CODE.length());
      char symbol = characters.charAt(random.nextInt(characters.length()));
      boolean sameMeaning = CODE.charAt(position) == '-' && symbol == ' ';
      if (symbol != CODE.charAt(position) && !sameMeaning) {
        changed.add(CODE.substring(0, position) + symbol + CODE.substring(position + 1));
      }
    }

    assertThat(changed)
        .allSatisfy(text ->
            assertThat(catchThrowableOfType(Exception.class, () -> ChallengeCode.read(text)))
                .isInstanceOf(ChallengeCodeException.class));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "hello", "MPX1-00000", "12345"})
  void saysThatATextWithoutThePrefixIsNoCode(String text) {
    assertThat(problemOf(text)).isEqualTo(ChallengeCodeProblem.NOT_A_CODE);
  }

  @Test
  void saysThatATextOfMoreThan100CharactersIsNoCode() {
    assertThat(problemOf(CODE + " ".repeat(101 - CODE.length())))
        .isEqualTo(ChallengeCodeProblem.NOT_A_CODE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"MPC", "MPC1", "MPC1-00000", "MPCX-00000", "MPC0-00000"})
  void saysThatACutOrGarbledCodeHasATypingMistake(String text) {
    assertThat(problemOf(text)).isEqualTo(ChallengeCodeProblem.TYPING_MISTAKE);
  }

  @Test
  void saysThatANewerVersionWasMadeByANewerGame() {
    assertThat(problemOf("MPC2-ANYTHING")).isEqualTo(ChallengeCodeProblem.NEWER_GAME);
  }

  @ParameterizedTest
  @CsvSource({"1, 1, 99", "1, 9, 1", "7, 1, 1"})
  void saysThatAnUnknownCategoryModeOrLevelWasMadeByANewerGame(int level, int mode, int category) {
    assertThat(problemOf(codeOf(level, mode, category, 1)))
        .isEqualTo(ChallengeCodeProblem.NEWER_GAME);
  }

  @Test
  void saysThatATargetThatNoRunCanReachIsNoCode() {
    assertThat(problemOf(codeOf(1, 1, 1, -1))).isEqualTo(ChallengeCodeProblem.NOT_A_CODE);
  }
}
