package micropolisj.presentation.client.mod;

import static micropolisj.presentation.client.mod.ManifestText.ADDED_LINE;
import static micropolisj.presentation.client.mod.ManifestText.with;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Broken JSON and members the game does not know. */
class ModManifestJsonTest {

  @ParameterizedTest
  @ValueSource(strings = {"{\"a\": [1]}", "null", "1.5"})
  void anUnknownMemberIsAWarning(String value) {
    assertThat(ManifestText.read(with("\"settings\": " + value)).getProblems())
        .containsExactly(
            ModProblem.warning(
                ModManifest.FILE_NAME, ADDED_LINE, "mod.problem.unknown_member", "settings"));
  }

  @Test
  void anUnknownMemberOfADependencyIsAWarning() {
    String json = with("\"dependencies\": [{\n\"optional\": true,\n\"id\": \"water-pack\"}]");
    assertThat(ManifestText.read(json).getProblems())
        .containsExactly(
            ModProblem.warning(
                ModManifest.FILE_NAME, ADDED_LINE + 1, "mod.problem.unknown_member", "optional"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "null", "[]", "\"mod\"", "{} {}"})
  void theFileHoldsExactlyOneObject(String json) {
    assertThat(ManifestText.read(json).getProblems())
        .extracting(ModProblem::messageKey)
        .containsExactly("mod.problem.not_an_object");
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\n\"id\" 1}", "{\n\"id\": \"a\"", "{\n\"id\": 1, \"id\": 2}"})
  void saysWhereTheJsonIsBroken(String json) {
    assertThat(ManifestText.read(json).getProblems())
        .extracting(ModProblem::messageKey, ModProblem::line)
        .containsExactly(tuple("mod.problem.syntax", 2));
  }

  @Test
  void quotesOnlyTheStartOfALongText() {
    assertThat(ManifestText.read(with("\"" + "x".repeat(5_000) + "\": 1")).getProblems())
        .first()
        .extracting(problem -> problem.arguments().getFirst().length())
        .isEqualTo(ManifestProblems.MAX_QUOTE_LENGTH);
  }
}
