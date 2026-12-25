package micropolisj.presentation.client.score.online;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import com.code_intelligence.jazzer.junit.FuzzTest;
import com.code_intelligence.jazzer.mutation.annotation.NotNull;
import java.security.PublicKey;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The files of a list come from a server that may be broken into: without the key nothing is
 * opened. Runs the seeds as regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class ListSignatureFuzzTest {

  private static final List<PublicKey> KEYS = List.of(Keys.pair().getPublic());

  static Stream<String> files() {
    return Stream.of(
        "{\"content\":\"{}\",\"signature\":\"MEUCIQ==\"}",
        "{\"content\":\"{\\\"path\\\":\\\"a\\\"}\",\"signature\":\"\"}",
        "{\"content\":[[[[[[[[]]]]]]]]}",
        "\u0000\uD800{",
        "{".repeat(2000));
  }

  @MethodSource("files")
  @FuzzTest(maxDuration = "5m")
  void opensNothingThatIsNotSigned(@NotNull String file) {
    assertThat(ListSignature.open(file.getBytes(UTF_8), "a", KEYS)).isEmpty();
  }
}
