package micropolisj.presentation.client.report;

import static micropolisj.presentation.client.report.IssueFixture.report;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpReportAnswerTest {

  private final Logger logger = Logger.getLogger(HttpReportService.class.getName());
  private Level level;

  // the expected failures stay out of the build output
  @BeforeEach
  void silenceLog() {
    level = logger.getLevel();
    logger.setLevel(Level.OFF);
  }

  @AfterEach
  void restoreLog() {
    logger.setLevel(level);
  }

  @Test
  void tellsThatTheReportArrived() throws IOException {
    try (ReportReceiver server = new ReportReceiver(204)) {
      assertThat(server.deliver("")).isTrue();
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {200, 302, 400, 429, 502})
  void tellsThatTheServerDidNotTakeTheReport(int refusal) throws IOException {
    try (ReportReceiver server = new ReportReceiver(refusal)) {
      assertThat(server.deliver("")).isFalse();
    }
  }

  @Test
  void tellsThatTheServerCannotBeReached() {
    // nothing listens on the first port
    HttpReportService service =
        new HttpReportService(URI.create("http://127.0.0.1:1/"), Duration.ofSeconds(5));

    assertThat(service.deliver(new ReportParcel(report("no power", ""), "", List.of()))).isFalse();
  }
}
