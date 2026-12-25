package micropolisj.presentation.client.score.online;

import static micropolisj.presentation.client.score.online.ListFileSamples.SUMMARY_PATH;
import static micropolisj.presentation.client.score.online.ListFileSamples.percentiles;
import static micropolisj.presentation.client.score.online.ListFileSamples.signed;
import static micropolisj.presentation.client.score.online.ListFileSamples.summary;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ListFilesSummaryTest {

  private static final String PAGES = "{\"first\":900,\"last\":800}";

  private static boolean isRead(String content) {
    return new ListFiles(List.of(ListFileSamples.KEYS.getPublic()))
        .summary(signed(content), SUMMARY_PATH, ScoreCategory.AFTER_10_YEARS)
        .isPresent();
  }

  @Test
  void readsASoundSummary() {
    assertThat(isRead(ListFileSamples.soundSummary())).isTrue();
  }

  @Test
  void readsAnEmptyList() {
    assertThat(isRead(summary(0, "", ""))).isTrue();
  }

  static Stream<String> damaged() {
    String sound = ListFileSamples.soundSummary();
    return Stream.of(
        summary(-1, "", ""),
        summary(2, "900,800", PAGES),
        summary(2, percentiles(800, 900), PAGES),
        summary(2, percentiles(900, -1), PAGES),
        summary(101, percentiles(900, 800), PAGES),
        summary(2, percentiles(900, 800), "{\"first\":800,\"last\":900}"),
        summary(2, percentiles(900, 800), "{\"first\":900}"),
        summary(2, percentiles(900, 800), "null"),
        sound.replace("\"count\":2,", ""),
        sound.replace("\"count\":2", "\"count\":\"2\""),
        sound.replace("\"2027-01-05T12:00:00Z\"", "null"));
  }

  @ParameterizedTest
  @MethodSource("damaged")
  void readsNothingOfADamagedSummary(String content) {
    assertThat(isRead(content)).isFalse();
  }

  @Test
  void readsNothingThatNobodySigned() {
    ListFiles files = new ListFiles(List.of(Keys.pair().getPublic()));

    assertThat(
            files.summary(
                signed(ListFileSamples.soundSummary()), SUMMARY_PATH, ScoreCategory.AFTER_10_YEARS))
        .isEmpty();
  }
}
