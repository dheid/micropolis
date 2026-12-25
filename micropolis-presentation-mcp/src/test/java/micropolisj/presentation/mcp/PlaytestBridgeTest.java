package micropolisj.presentation.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class PlaytestBridgeTest {

  private static final ObjectMapper JSON = new ObjectMapper();

  @Test
  void newCityReturnsAnAnswer() {
    try (PlaytestBridge bridge = new PlaytestBridge()) {
      JsonNode answer = JSON.readTree(bridge.send("{\"command\":\"new\",\"seed\":42}"));
      assertThat(answer.path("problem").isMissingNode()).isTrue();
    }
  }

  @Test
  void sequentialCommandsReturnDistinctAnswersInOrder() {
    try (PlaytestBridge bridge = new PlaytestBridge()) {
      bridge.send("{\"command\":\"new\",\"seed\":42}");
      JsonNode stepped = JSON.readTree(bridge.send("{\"command\":\"step\",\"steps\":16}"));
      assertThat(stepped.path("result").path("steps").asInt()).isEqualTo(16);
    }
  }

  @Test
  @SuppressWarnings(
      "PMD.UseTryWithResources") // the test closes the bridge to prove send restarts it
  void closeThenSendRestartsTheProcess() {
    PlaytestBridge bridge = new PlaytestBridge();
    try {
      bridge.close();
      JsonNode answer = JSON.readTree(bridge.send("{\"command\":\"new\",\"seed\":7}"));
      assertThat(answer.path("problem").isMissingNode()).isTrue();
    } finally {
      bridge.close();
    }
  }

  @Test
  void shortTimeoutReportsAFailure() {
    try (PlaytestBridge bridge = new PlaytestBridge(Duration.ofMillis(1))) {
      assertThatThrownBy(() -> bridge.send("{\"command\":\"new\",\"seed\":42}"))
          .isInstanceOf(IllegalStateException.class);
    }
  }
}
