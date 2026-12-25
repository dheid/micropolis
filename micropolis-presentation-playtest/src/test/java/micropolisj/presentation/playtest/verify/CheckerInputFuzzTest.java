package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThatNoException;

import com.code_intelligence.jazzer.junit.FuzzTest;
import com.code_intelligence.jazzer.mutation.annotation.NotNull;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.core.JacksonException;

/**
 * Submissions, requests and verdicts come from strangers or from the job that reads their data: any
 * bytes are read or refused. Runs the seeds as regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class CheckerInputFuzzTest {

  private static final String ID = Arrival.idOf(1);

  static Stream<String> texts() {
    return Stream.of(
        Arrival.of10Years(1, 5).json(),
        "{\"id\":\"" + ID + "\",\"secret\":\"" + Arrival.SECRET + "\"}",
        "{\"accepted\":true,\"value\":5,\"facts\":{}}",
        "{\"entries\":[],\"statuses\":[],\"published\":{}}",
        "null",
        "[[[[[[[[",
        "1".repeat(2000),
        "{\"value\":1e999999999}");
  }

  private static boolean isRead(Runnable reading) {
    try {
      reading.run();
    } catch (JacksonException | IllegalArgumentException refused) {
      return false;
    }
    return true;
  }

  @MethodSource("texts")
  @FuzzTest(maxDuration = "5m")
  void readsOrRefusesAnyBytes(@NotNull String text) {
    byte[] bytes = text.getBytes(UTF_8);

    assertThatNoException()
        .isThrownBy(() -> {
          isRead(() -> SubmittedRun.parse(ID, bytes));
          isRead(() -> RemovalRequest.parse(ID, bytes));
          isRead(() -> Verdict.parse(bytes));
          isRead(() -> CheckerState.parse(bytes));
        });
  }
}
