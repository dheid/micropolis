package micropolisj.presentation.client.mod;

import static java.nio.charset.StandardCharsets.UTF_16;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Manifests are untrusted input: whatever they contain, reading gives a manifest or problems and
 * throws nothing. Runs the seeds as regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class ModManifestFuzzTest {

  static Stream<Arguments> manifests() {
    String everything =
        ManifestText.with(
            """
            "homepage": "https://example.org",
            "gameVersion": ">=3.11",
            "dependencies": [{"id": "water-pack", "version": ">=2"}],
            "conflicts": [{"id": "old-pack"}],
            "loadAfter": ["sound-pack"],
            "later": {"a": [1, 2.5, true, null]}\
            """);
    return Stream.of(
            everything.getBytes(UTF_8),
            everything.getBytes(UTF_16),
            everything.substring(0, 60).getBytes(UTF_8),
            ManifestText.replacing("\"Night City\"", "{\"en\": \"a\", \"x-y\": null}")
                .getBytes(UTF_8),
            "[".repeat(5_000).getBytes(UTF_8),
            "{\"later\":".repeat(5_000).getBytes(UTF_8),
            "{\"formatVersion\": 1e999999999}".getBytes(UTF_8),
            new byte[] {'{', '"', (byte) 0xFF, (byte) 0xFE, '"'},
            new byte[0])
        .map(bytes -> Arguments.of((Object) bytes));
  }

  @MethodSource("manifests")
  @FuzzTest(maxDuration = "5m")
  void readsOrRejectsAnyManifest(byte[] json) {
    ModManifestReader.read(json)
        .getValue()
        .ifPresent(manifest -> manifest.name().inLanguage(Locale.GERMAN));
  }
}
