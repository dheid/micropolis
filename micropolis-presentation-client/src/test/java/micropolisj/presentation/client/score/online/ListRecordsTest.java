package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.RunFacts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.json.JsonMapper;

/** The game reads the content of a list back into these records. */
class ListRecordsTest {

  private static final Instant UPDATED = Instant.parse("2027-01-05T12:00:00Z");

  private static final ListRow ROW =
      new ListRow(
          1,
          "11111111-1111-1111-1111-111111111111",
          new ListedName(12, 63, 4821),
          1554,
          LocalDate.of(2027, 1, 4),
          Platform.DESKTOP,
          "DE",
          "3.11.0",
          new RunFacts(2280, 682, null, null, null, 7, null, null, null, null, null));

  static Stream<ListContent> contents() {
    return Stream.of(
        new ListSummary("a/summary.json", UPDATED, 1, List.of(5), List.of(new PageRange(5, 5))),
        new ListPage("a/page-1.json", UPDATED, List.of(ROW)),
        new RunStatus("status/a.json", UPDATED, StatusState.LISTED, null),
        new RunStatus("status/a.json", UPDATED, StatusState.REFUSED, RefusalReason.CLOSED));
  }

  @ParameterizedTest
  @MethodSource("contents")
  void isReadAsItWasWritten(ListContent content) {
    JsonMapper json = JsonMapper.shared();

    assertThat(json.readValue(json.writeValueAsString(content), content.getClass()))
        .isEqualTo(content);
  }

  @Test
  void writesTimesAndNamesAsText() {
    assertThat(JsonMapper.shared().writeValueAsString(new ListPage("p", UPDATED, List.of(ROW))))
        .contains(
            "\"updated\":\"2027-01-05T12:00:00Z\"",
            "\"day\":\"2027-01-04\"",
            "\"platform\":\"desktop\"",
            "\"name\":{\"adjective\":12,\"noun\":63,\"number\":4821}");
  }
}
