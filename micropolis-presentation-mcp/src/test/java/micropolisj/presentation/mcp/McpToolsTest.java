package micropolisj.presentation.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class McpToolsTest {

  @Test
  void observeReturnsTheCityStatus() {
    try (PlaytestBridge bridge = new PlaytestBridge()) {
      List<SyncToolSpecification> tools = McpTools.specifications(bridge);
      call(tools, "new_city", Map.of("seed", 42L));
      call(tools, "step", Map.of("steps", 768L));
      CallToolResult observed = call(tools, "observe", Map.of());
      assertThat(observed.isError()).isFalse();
    }
  }

  @Test
  void observeSummarisesFundsAndPopulation() {
    try (PlaytestBridge bridge = new PlaytestBridge()) {
      List<SyncToolSpecification> tools = McpTools.specifications(bridge);
      call(tools, "new_city", Map.of("seed", 42L));
      CallToolResult observed = call(tools, "observe", Map.of());
      assertThat(((TextContent) observed.content().getFirst()).text()).contains("population=");
    }
  }

  @Test
  void buildForwardsTheToolAndCoordinates() {
    try (PlaytestBridge bridge = new PlaytestBridge()) {
      List<SyncToolSpecification> tools = McpTools.specifications(bridge);
      call(tools, "new_city", Map.of("seed", 42L));
      CallToolResult built =
          call(tools, "build", Map.of("tool", "ROADS", "x", 5, "y", 50, "toX", 10, "toY", 50));
      assertThat(built.isError()).isFalse();
    }
  }

  private static CallToolResult call(
      List<SyncToolSpecification> tools, String name, Map<String, Object> arguments) {
    SyncToolSpecification specification =
        tools.stream().filter(spec -> spec.tool().name().equals(name)).findFirst().orElseThrow();
    return specification
        .callHandler()
        .apply(null, CallToolRequest.builder(name).arguments(arguments).build());
  }
}
