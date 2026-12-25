package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.security.KeyPair;
import org.junit.jupiter.api.Test;

/** The status that says that a removal is done. */
class SignedRemovalTest {

  private final KeyPair keys = StatusFiles.pair();

  @Test
  void tellsThatARunIsRemoved() throws IOException {
    try (ScoreServer server = new ScoreServer()) {
      server.setStatus(200);
      server.setAnswer(StatusFiles.signed(StatusFiles.PATH, "\"state\":\"REMOVED\"", keys));

      assertThat(server.service(keys.getPublic()).status(ID).toCompletableFuture().join())
          .isEqualTo(new RunCheck(CheckState.REMOVED, null));
    }
  }
}
