package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThatCode;

import com.code_intelligence.jazzer.junit.FuzzTest;
import com.code_intelligence.jazzer.mutation.annotation.NotNull;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Even a signed file with any content is read or left alone, never an exception. Runs the seeds as
 * regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class ListFilesFuzzTest {

  private static final ListFiles FILES = new ListFiles(List.of(ListFileSamples.KEYS.getPublic()));

  static Stream<String> contents() {
    return Stream.of(
        ListFileSamples.soundSummary(),
        ListFileSamples.page(ListFileSamples.row(101, 900)),
        "{\"path\":\"a/summary.json\",\"count\":2147483647}",
        "{\"path\":\"a/page-2.json\",\"entries\":[null]}",
        "{\"path\":\"a/summary.json\",\"updated\":\"+1000000000-12-31T23:59:59Z\"}");
  }

  @MethodSource("contents")
  @FuzzTest(maxDuration = "5m")
  void readsAnySignedContentWithoutAnException(@NotNull String content) {
    byte[] file = ListFileSamples.signed(content);

    assertThatCode(
            () -> {
              FILES.summary(file, ListFileSamples.SUMMARY_PATH, ScoreCategory.AFTER_10_YEARS);
              FILES.page(file, ListFileSamples.PAGE_PATH, ScoreCategory.RACE_TO_10_000, 2);
            })
        .doesNotThrowAnyException();
  }
}
