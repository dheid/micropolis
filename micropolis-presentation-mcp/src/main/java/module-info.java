// The MCP server: a presentation adapter over the playtest session.
// The SDK core is an automatic module, so requiring it warns under -Xlint:all.
@SuppressWarnings("requires-automatic")
module micropolis.presentation.mcp {
  requires com.google.common;
  requires io.modelcontextprotocol.sdk.mcp.core;
  requires micropolis.presentation.playtest;
  requires org.jspecify;
  requires static lombok;
  requires tools.jackson.databind;

  exports micropolisj.presentation.mcp;
}
