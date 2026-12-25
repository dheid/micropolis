package micropolisj.presentation.mcp;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;

/** Entry point of the MCP server: tools on stdout, one {@code Playtest} process behind them. */
public final class McpServer {

  private McpServer() {}

  // the shutdown hook closes the bridge when the client ends the session
  @SuppressWarnings({"PMD.CloseResource", "PMD.DoNotUseThreads"})
  public static void main(String[] args) {
    StdioServerTransportProvider transportProvider =
        new StdioServerTransportProvider(McpJsonDefaults.getMapper());
    PlaytestBridge bridge = new PlaytestBridge();
    Runtime.getRuntime().addShutdownHook(new Thread(bridge::close));
    // build() starts the stdio session; its non-daemon threads keep the JVM alive
    io.modelcontextprotocol.server.McpServer.sync(transportProvider)
        .serverInfo("micropolis", "1.0.0")
        .capabilities(ServerCapabilities.builder().tools(true).build())
        .tools(McpTools.specifications(bridge))
        .build();
  }
}
