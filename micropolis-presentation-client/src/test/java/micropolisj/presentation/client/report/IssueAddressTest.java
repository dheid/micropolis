package micropolisj.presentation.client.report;

import static micropolisj.presentation.client.report.IssueFixture.report;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class IssueAddressTest {

  private static final String TRACE =
      "java.lang.IllegalStateException: broken\n"
          + "\tat micropolisj.gameplay.City.step(City.java:12)\n".repeat(300)
          + "Caused by: java.lang.ArithmeticException: / by zero";

  private static String decodedQuery(IssueReport report) {
    return URLDecoder.decode(IssueAddress.uriFor(report).getRawQuery(), StandardCharsets.UTF_8);
  }

  @Test
  void opensTheBugReportFormOfTheRepository() {
    assertThat(IssueAddress.uriFor(report("no power", "")).toString())
        .startsWith("https://github.com/dheid/micropolis/issues/new?template=bug_report.yml&");
  }

  @Test
  void fillsTheFieldsOfTheForm() {
    assertThat(decodedQuery(report("no power & no water", "")))
        .contains(
            "&what=no power & no water&steps=ROADS at 1,2: SUCCESS&version=2.2.0 (build abc1234)");
  }

  @Test
  void leavesOutEmptyFields() {
    assertThat(decodedQuery(report("no power", ""))).doesNotContain("logs=");
  }

  @Test
  void takesTheFirstLineAsTitle() {
    assertThat(decodedQuery(report("no power\nat all", ""))).contains("&title=no power&");
  }

  @Test
  void shortensALongStackTraceToTheLimitOfTheAddress() {
    assertThat(IssueAddress.uriFor(report("crash", TRACE)).toString())
        .hasSizeLessThanOrEqualTo(IssueAddress.MAX_LENGTH);
  }

  @Test
  void keepsTheStartAndTheCauseOfAShortenedStackTrace() {
    assertThat(decodedQuery(report("crash", TRACE)))
        .contains("IllegalStateException: broken", "[…]", "ArithmeticException: / by zero");
  }

  @Test
  void keepsWhatThePlayerWroteWhenTheStackTraceIsShortened() {
    assertThat(decodedQuery(report("crash ".repeat(100), TRACE))).contains("crash ".repeat(100));
  }

  @Test
  void keepsWhatThePlayerWroteWhenTheRecordedTextsAreShortened() {
    String happened = "no power ".repeat(100);
    IssueReport full =
        report(happened, TRACE).withSteps("ROADS\n".repeat(400)).withDetails("week\n".repeat(500));

    assertThat(decodedQuery(full)).contains(happened);
  }

  @Test
  void shortensLongTextOfCharactersThatTakeManyBytes() {
    assertThat(IssueAddress.uriFor(report("😀道".repeat(2000), "")).toString())
        .hasSizeLessThanOrEqualTo(IssueAddress.MAX_LENGTH);
  }
}
