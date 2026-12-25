package micropolisj.presentation.client.score.online;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.KeyPair;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import tools.jackson.databind.json.JsonMapper;

/** Signed files of a list as the checker stores them. */
final class ListFileSamples {

  static final KeyPair KEYS = Keys.pair();

  static final String SUMMARY_PATH = "a/summary.json";

  static final String PAGE_PATH = "a/page-2.json";

  private static final String UPDATED = "\"updated\":\"2027-01-05T12:00:00Z\"";

  private ListFileSamples() {}

  static byte[] signed(String content) {
    return JsonMapper.shared()
        .writeValueAsString(ListSignature.sign(content, KEYS.getPrivate()))
        .getBytes(UTF_8);
  }

  /** A summary of two entries, of which the given parts can be spoiled. */
  static String summary(int count, String percentiles, String pages) {
    return "{\"path\":\""
        + SUMMARY_PATH
        + "\","
        + UPDATED
        + ",\"count\":"
        + count
        + ",\"percentiles\":["
        + percentiles
        + "],\"pages\":["
        + pages
        + "]}";
  }

  static String percentiles(int best, int worst) {
    return IntStream.rangeClosed(0, 100)
        .mapToObj(p -> String.valueOf(p < 50 ? best : worst))
        .collect(Collectors.joining(","));
  }

  static String soundSummary() {
    return summary(2, percentiles(900, 800), "{\"first\":900,\"last\":800}");
  }

  static String row(int rank, int value) {
    return "{\"rank\":"
        + rank
        + ",\"id\":\"00000000-0000-4000-8000-000000000001\",\"name\":{\"adjective\":1,"
        + "\"noun\":2,\"number\":1234},\"value\":"
        + value
        + ",\"day\":\"2027-01-04\",\"platform\":\"desktop\",\"country\":\"DE\","
        + "\"version\":\"3.12.0\"}";
  }

  static String page(String rows) {
    return "{\"path\":\"" + PAGE_PATH + "\"," + UPDATED + ",\"entries\":[" + rows + "]}";
  }
}
