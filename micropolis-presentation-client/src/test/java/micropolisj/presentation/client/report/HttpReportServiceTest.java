package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpReportServiceTest {

  private ReportReceiver server;

  @BeforeEach
  void startServer() throws IOException {
    server = new ReportReceiver(204);
  }

  @AfterEach
  void stopServer() {
    server.close();
  }

  @Test
  void postsTheTitleAndTheTextWithTheHeaderOfTheGame() {
    server.deliver("");

    assertThat(server.getReceived())
        .singleElement()
        .asString()
        .startsWith("POST 1 title=no+power&text=What+happened%3F%0Ano+power%0A");
  }

  @Test
  void postsTheReplyAddress() {
    server.deliver("a@example.org");

    assertThat(server.getReceived()).singleElement().asString().endsWith("&reply=a%40example.org");
  }

  @Test
  void postsTheFilesInTheUrlAlphabet() {
    server.deliver("", ReportFile.picture(new byte[] {-1, -1}), ReportFile.city(new byte[] {-5}));

    assertThat(server.getReceived()).singleElement().asString().endsWith("&picture=__8&city=-w");
  }

  @Test
  void sendsToTheReportServerByDefault() {
    assertThat(HttpReportService.ofGame(new Properties()))
        .isEqualTo(
            new HttpReportService(
                URI.create("https://micropolis-report.daniel-heid.de/"), Duration.ofSeconds(30)));
  }
}
