package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import com.code_intelligence.jazzer.junit.FuzzTest;
import com.code_intelligence.jazzer.mutation.annotation.NotNull;
import java.util.stream.Stream;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * A code comes from somebody else: any text is read or refused with a reason. Runs the seeds as
 * regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class ChallengeCodeFuzzTest {

  static Stream<String> texts() {
    String code =
        new ChallengeCode(-5, 1, GameMode.MODERN, ScoreCategory.RACE_TO_100_000, 12).write();
    return Stream.of(
        code,
        code.substring(0, code.length() - 1),
        "MPC1-ZZZZZ-ZZZZZ-ZZZZZ-ZZZZZ-ZZZZZ",
        "MPC1-00000-00000-00000-00000-00000",
        "MPC9",
        "mpc1-ıiİ",
        "\u0000\uD800- ",
        "A".repeat(200));
  }

  @MethodSource("texts")
  @FuzzTest(maxDuration = "5m")
  void readsOrRefusesAnyText(@NotNull String text) {
    ChallengeCode code;
    try {
      code = ChallengeCode.read(text);
    } catch (ChallengeCodeException refused) {
      return;
    }
    assertThat(code.write()).startsWith("MPC1-");
  }
}
