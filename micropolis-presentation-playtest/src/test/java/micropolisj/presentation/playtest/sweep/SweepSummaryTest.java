package micropolisj.presentation.playtest.sweep;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import micropolisj.presentation.playtest.answer.ByZone;
import micropolisj.presentation.playtest.forecast.Outlook;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class SweepSummaryTest {

  private static final Outlook OUTLOOK = new Outlook(1, 2, new ByZone(3, 4, 5), 6, 7);
  private static final Outlook OTHER = new Outlook(11, 12, new ByZone(13, 14, 15), 16, 17);

  /** The numbers of a JSON object by their path; a spread counts as its median. */
  private static Map<String, Integer> numbers(JsonNode node, String path) {
    if (node.has("median")) {
      return numbers(node.get("median"), path);
    }
    if (node.isNumber()) {
      return new TreeMap<>(Map.of(path, node.intValue()));
    }
    Map<String, Integer> numbers = new TreeMap<>();
    node.properties()
        .forEach(
            member -> numbers.putAll(numbers(member.getValue(), path + "/" + member.getKey())));
    return numbers;
  }

  private static JsonNode json(Record value) {
    return Protocol.JSON.valueToTree(value);
  }

  @Test
  void summarizesEveryNumberOfAnOutlookUnderItsName() {
    JsonNode summary = json(SweepSummary.ofOutlooks(List.of(SweepLine.played(1, OUTLOOK))));

    assertThat(numbers(summary.path("summary"), "")).isEqualTo(numbers(json(OUTLOOK), ""));
  }

  @Test
  void leavesOutFailedSeedsAndSaysHowManyItCounts() {
    List<SweepLine> lines =
        List.of(
            SweepLine.played(1, OUTLOOK), SweepLine.failed(2, "no"), SweepLine.played(3, OTHER));

    assertThat(SweepSummary.ofOutlooks(lines))
        .isEqualTo(new SweepSummary(OutlookSpread.over(List.of(OUTLOOK, OTHER)), null, 2));
  }

  @Test
  void namesTheSpreadOfAComparisonDifferently() {
    assertThat(SweepSummary.ofDifferences(List.of(SweepLine.compared(1, OUTLOOK))))
        .isEqualTo(new SweepSummary(null, OutlookSpread.over(List.of(OUTLOOK)), 1));
  }

  @Test
  void hasNoSpreadWhenEverySeedFailed() {
    assertThat(json(SweepSummary.ofOutlooks(List.of(SweepLine.failed(1, "no")))))
        .hasToString("{\"seeds\":0}");
  }
}
