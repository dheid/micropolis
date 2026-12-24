package micropolisj.presentation.client.mod;

import static micropolisj.presentation.client.mod.ManifestText.ADDED_LINE;
import static micropolisj.presentation.client.mod.ManifestText.replacing;
import static micropolisj.presentation.client.mod.ManifestText.with;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Each defect of a manifest gives one problem with the line it is in. */
class ModManifestProblemsTest {

  private static final String ID = "\"night-city\"";
  private static final String VERSION = "\"1.2.0\"";
  private static final String NAME = "\"Night City\"";
  private static final String LICENSE = "\"CC-BY-4.0\"";
  private static final String FORMAT = "\"formatVersion\": 1";

  private static final String NAME_MEMBER = "name";
  private static final String MISSING = "missing";
  private static final String WRONG_TYPE = "wrong_type";

  static Stream<Arguments> defects() {
    return Stream.of(
        defect(replacing("  \"id\": \"night-city\",\n", ""), 1, MISSING, "id"),
        defect(replacing(NAME, "null"), 1, MISSING, NAME_MEMBER),
        defect(replacing(NAME, "\" \""), 4, MISSING, NAME_MEMBER),
        defect(replacing(FORMAT, "\"format\": 1"), 1, MISSING, "formatVersion"),
        defect(replacing("[\"Ada\"]", "[]"), 6, MISSING, "authors"),
        defect(replacing("\"Ada\"", "\"Ada\", \"\""), 6, MISSING, "authors"),
        defect(replacing(VERSION, "1.2"), 5, WRONG_TYPE, "version"),
        defect(replacing(ID, "[\"a\"]"), 3, WRONG_TYPE, "id"),
        defect(replacing("[\"Ada\"]", "\"Ada\""), 6, WRONG_TYPE, "authors"),
        defect(replacing("\"Ada\"", "null"), 6, WRONG_TYPE, "authors[0]"),
        defect(replacing(FORMAT, "\"formatVersion\": \"1\""), 2, WRONG_TYPE, "formatVersion"),
        defect(replacing(FORMAT, "\"formatVersion\": 99999999999"), 2, WRONG_TYPE, "formatVersion"),
        defect(replacing(ID, "\"Night City\""), 3, "id", "Night City"),
        defect(replacing(VERSION, "\"1.2\""), 5, "version", "1.2"),
        defect(replacing(LICENSE, "\"free for all\""), 7, "license", "free for all"),
        defect(replacing(NAME, "{\"de\": \"Nacht\"}"), 4, "english", NAME_MEMBER),
        defect(
            replacing(NAME, "{\"en\": \"Night\", \"pt_BR\": \"Noite\"}"), 4, "language", "pt_BR"),
        defect(replacing("City", "C".repeat(200)), 4, "too_long", NAME_MEMBER, "100"),
        defect(
            with("\"homepage\": \"" + "h".repeat(101) + "\""),
            ADDED_LINE,
            "too_long",
            "homepage",
            "100"),
        defect(
            with("\"loadAfter\": [" + "\"water-pack\",".repeat(100) + "\"water-pack\"]"),
            ADDED_LINE,
            "too_many",
            "loadAfter",
            "100"),
        defect(with("\"loadAfter\": [\n\"Water\"]"), ADDED_LINE + 1, "id", "Water"),
        defect(with("\"conflicts\": [\n{}]"), ADDED_LINE + 1, MISSING, "conflicts[0].id"),
        defect(
            with("\"dependencies\": [{\"id\":\n7}]"),
            ADDED_LINE + 1,
            WRONG_TYPE,
            "dependencies[0].id"),
        defect(replacing(FORMAT, "\"formatVersion\": 0"), 2, "format_unknown", "0"));
  }

  private static Arguments defect(String json, int line, String key, String... arguments) {
    return Arguments.of(
        json, ModProblem.error(ModManifest.FILE_NAME, line, "mod.problem." + key, arguments));
  }

  @ParameterizedTest
  @MethodSource("defects")
  void namesTheDefectAndItsLine(String json, ModProblem expected) {
    assertThat(ManifestText.read(json).getProblems()).contains(expected);
  }

  @ParameterizedTest
  @MethodSource("defects")
  void givesNoManifestWithADefect(String json) {
    assertThat(ManifestText.read(json).getValue()).isEmpty();
  }

  @Test
  void collectsAllDefectsOfTheValues() {
    String json = replacing(VERSION, "\"new\"").replace(ID, "\"X\"");
    assertThat(ManifestText.read(json).getProblems()).hasSize(2);
  }

  @Test
  void aNewerFormatIsTheOnlyProblemWhateverElseChanged() {
    String json = replacing(FORMAT, "\"formatVersion\": 2").replace(ID, "{\"a\": 1}");
    assertThat(ManifestText.read(json).getProblems())
        .containsExactly(
            ModProblem.error(ModManifest.FILE_NAME, 2, "mod.problem.format_newer", "2"));
  }
}
