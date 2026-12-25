package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class ChallengeCodeTest {

  private static final ChallengeCode CODE =
      new ChallengeCode(
          -1_234_567_890_123_456_789L, 2, GameMode.CLASSIC, ScoreCategory.AFTER_25_YEARS, 7);

  @ParameterizedTest
  @EnumSource(
      mode = EnumSource.Mode.EXCLUDE,
      names = {"SCENARIO", "WEEKLY"})
  void readsWhatItWroteInEveryCategory(ScoreCategory category) throws ChallengeCodeException {
    ChallengeCode code =
        new ChallengeCode(Long.MIN_VALUE, 0, GameMode.MODERN, category, Integer.MAX_VALUE);

    assertThat(ChallengeCode.read(code.write())).isEqualTo(code);
  }

  static Stream<ChallengeCode> extremes() {
    return Stream.of(
        CODE,
        new ChallengeCode(Long.MAX_VALUE, 1, GameMode.MODERN, ScoreCategory.RACE_TO_50_000, 0),
        new ChallengeCode(-1, 2, GameMode.CLASSIC, ScoreCategory.RACE_TO_10_000, 1));
  }

  @ParameterizedTest
  @MethodSource("extremes")
  void keepsAll64BitsOfTheSeed(ChallengeCode code) throws ChallengeCodeException {
    assertThat(ChallengeCode.read(code.write()).seed()).isEqualTo(code.seed());
  }

  @Test
  void writesAVersionAndGroupsOfFive() {
    assertThat(CODE.write()).matches("MPC1(-[0-9A-HJKMNP-TV-Z]{5}){5}");
  }

  @Test
  void keepsTheTextOfACodeForGood() {
    // a friend with another release reads this: never change the numbers
    ChallengeCode code =
        new ChallengeCode(1, 1, GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, 500);

    assertThat(code.write()).isEqualTo("MPC1-00000-00000-00208-10400-00FMM");
  }

  @Test
  void readsLowerCaseWithoutHyphensAndWithSpaces() throws ChallengeCodeException {
    String text = CODE.write().toLowerCase(Locale.ROOT).replace("-", "");

    assertThat(ChallengeCode.read(" " + text.substring(0, 9) + " \n" + text.substring(9)))
        .isEqualTo(CODE);
  }

  @ParameterizedTest
  @EnumSource(names = {"SCENARIO", "WEEKLY"})
  void hasNoCodeForACategoryThatNoOrdinaryMapPlays(ScoreCategory category) {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new ChallengeCode(1, 0, GameMode.MODERN, category, 1));
  }

  @Test
  void refusesValuesThatNoRunHas() {
    assertThat(List.of(new int[] {-1, 1}, new int[] {3, 1}, new int[] {0, -1}))
        .allSatisfy(values ->
            assertThatIllegalArgumentException()
                .isThrownBy(() ->
                    new ChallengeCode(
                        1, values[0], GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, values[1])));
  }
}
