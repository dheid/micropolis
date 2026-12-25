package micropolisj.presentation.client.score.publishing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpScoreAddressTest {

  @Test
  void usesTheServerOfTheGameByDefault() {
    Executor executor = Runnable::run;

    assertThat(HttpScoreService.ofGame(new Properties(), List.of(), executor))
        .isEqualTo(
            new HttpScoreService(
                URI.create("https://micropolis-scores.daniel-heid.de/"),
                Duration.ofSeconds(30),
                List.of(),
                executor));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "http://micropolis-scores.daniel-heid.de/",
        "http://192.168.0.1/",
        "http://localhost.example.org/",
        "ftp://localhost/",
        "file:///tmp/x",
        "micropolis"
      })
  void refusesAnAddressThatIsNeitherHttpsNorThisComputer(String address) {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new HttpScoreService(
                URI.create(address), Duration.ofSeconds(1), List.of(), Runnable::run));
  }

  @ParameterizedTest
  @ValueSource(strings = {"https://example.org/", "http://localhost:1/", "http://[::1]:1/"})
  void takesHttpsAndThisComputer(String address) {
    assertThat(
            new HttpScoreService(
                URI.create(address), Duration.ofSeconds(1), List.of(), Runnable::run))
        .isNotNull();
  }
}
