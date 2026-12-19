package micropolisj.presentation.client.update;

import static micropolisj.presentation.client.update.ReleaseAnswers.RUNNING;
import static micropolisj.presentation.client.update.ReleaseAnswers.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** The check when the server gives no answer. */
class UpdateCheckFailureTest {

  @Test
  void reportsMissingNetwork() {
    ReleaseSource offline =
        () -> {
          throw new IOException("no route");
        };

    assertThat(run(RUNNING, offline).status()).isEqualTo(UpdateStatus.OFFLINE);
  }

  @Test
  void reportsTheRateLimit() {
    ReleaseSource limited =
        () -> {
          throw new RateLimitedException();
        };

    assertThat(run(RUNNING, limited).status()).isEqualTo(UpdateStatus.RATE_LIMITED);
  }

  @Test
  void needsNoNetworkWhenTheRunningVersionIsUnknown() {
    ReleaseSource unused =
        () -> {
          throw new AssertionError("no request expected");
        };

    assertThat(run("unknown", unused).status()).isEqualTo(UpdateStatus.UNKNOWN_VERSION);
  }
}
