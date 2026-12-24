package micropolisj.presentation.client.mod;

import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.exc.InputCoercionException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

/**
 * Reads the manifest of a mod. Broken JSON and a value of the wrong type end the reading, so they
 * are the last problem; the defects of the values are all collected.
 */
public final class ModManifestReader {

  /** Strict, so that the creator of a mod sees a mistake instead of a guess of the library. */
  private static final JsonMapper JSON =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .withCoercionConfig(
              LogicalType.Textual,
              text ->
                  text.setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                      .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                      .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
          .changeDefaultNullHandling(nulls -> nulls.withContentNulls(Nulls.FAIL))
          .build();

  private ModManifestReader() {}

  /** Reads the content of a {@code mod.json}, whatever it is. */
  public static ModReading<ModManifest> read(byte[] json) {
    ManifestProblems problems = new ManifestProblems();
    try {
      if (hasKnownFormat(json, problems)) {
        Located<ManifestJson> manifest =
            JSON.readerFor(new TypeReference<Located<ManifestJson>>() {}).readValue(json);
        return new ManifestCheck(problems)
            .check(manifest)
            .map(checked -> ModReading.success(checked, problems.toList()))
            .orElseGet(() -> ModReading.failure(problems.toList()));
      }
    } catch (JacksonException e) {
      report(e, problems);
    }
    return ModReading.failure(problems.toList());
  }

  /**
   * Looks at the version of the format alone first, because everything else may have changed in a
   * newer one. A missing version is left to the check of the members.
   */
  private static boolean hasKnownFormat(byte[] json, ManifestProblems problems) {
    @Nullable FormatJson format = JSON.readValue(json, FormatJson.class);
    if (format == null) {
      problems.addError(1, "mod.problem.not_an_object");
      return false;
    }
    Located<Integer> version = format.formatVersion();
    if (version == null || version.value() == ModManifest.FORMAT_VERSION) {
      return true;
    }
    problems.addError(
        version.line(),
        version.value() > ModManifest.FORMAT_VERSION
            ? "mod.problem.format_newer"
            : "mod.problem.format_unknown",
        version.value().toString());
    return false;
  }

  private static void report(JacksonException e, ManifestProblems problems) {
    int line =
        e.getLocation() == null
            ? ModProblem.NO_LINE
            : Math.max(e.getLocation().getLineNr(), ModProblem.NO_LINE);
    if (e instanceof MismatchedInputException || e instanceof InputCoercionException) {
      if (e.getPath().isEmpty()) {
        problems.addError(line, "mod.problem.not_an_object");
      } else {
        problems.addError(line, "mod.problem.wrong_type", member(e.getPath()));
      }
    } else {
      problems.addError(line, "mod.problem.syntax", e.getOriginalMessage());
    }
  }

  /** Where the value is, such as {@code dependencies[0].id}. */
  private static String member(List<JacksonException.Reference> path) {
    StringBuilder member = new StringBuilder();
    for (JacksonException.Reference step : path) {
      if (step.getPropertyName() == null) {
        member.append('[').append(step.getIndex()).append(']');
      } else {
        member.append(member.isEmpty() ? "" : ".").append(step.getPropertyName());
      }
    }
    return member.toString();
  }
}
