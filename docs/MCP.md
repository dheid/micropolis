# MCP Server

The MCP server lets an AI agent play Micropolis through the [Model Context Protocol](https://modelcontextprotocol.io),
without a window, screenshots, or shell scripts. It is a presentation adapter: it changes no gameplay,
no simulation, and no save format. The module is `micropolis-presentation-mcp`.

## Start it

The server speaks MCP over stdio and is started as a subprocess of the MCP client:

```bash
java -cp build/libs/micropolis-*.jar micropolisj.presentation.mcp.McpServer
```

The player JAR's `Main-Class` is the game itself, so the server is started with `-cp`, not `java -jar`.
Behind the server, one `Playtest` process (see [PLAYTESTING.md](PLAYTESTING.md)) holds the city:
each tool call writes one JSON Lines command and reads one answer line, in order. A dead `Playtest`
process is restarted transparently on the next tool call.

## Client config

```json
{
  "mcpServers": {
    "micropolis": {
      "command": "java",
      "args": ["-cp", "/path/to/micropolis-3.11.0.jar", "micropolisj.presentation.mcp.McpServer"]
    }
  }
}
```

## Tools

|      Tool      | Playtest command |                                          Purpose                                           |
|----------------|------------------|--------------------------------------------------------------------------------------------|
| `new_city`     | `new`            | Found a city with a seed                                                                   |
| `terrain_city` | `terrain`        | Found a city on a terrain sketch                                                           |
| `build`        | `tool`           | Use a tool (`ROADS`, `RESIDENTIAL`, `COMMERCIAL`, `INDUSTRIAL`, `POWERPLANT`, `WIRE`, ...) |
| `step`         | `step`           | Advance the simulation (16 steps = one week, 768 = one year)                               |
| `observe`      | `status` (full)  | Read date, funds, population, demand, tax, score, problems                                 |
| `set_funds`    | `funds`          | Set the funds of a terrain city                                                            |
| `set_tax`      | `tax`            | Set the tax percent                                                                        |
| `set_option`   | `set`            | Enable or disable a city option                                                            |
| `query`        | `query`          | Read one tile of the map                                                                   |
| `map_summary`  | `map`            | Read the whole map or a section                                                            |
| `save_city`    | `save`           | Save the city to a file                                                                    |
| `load_city`    | `load`           | Load a city from a file                                                                    |

Every tool returns the `Playtest` answer verbatim as structured JSON plus a short text summary, so
rejections (`error`) and findings are visible, not just success.

## Limits

The server is local-only: stdio, no network listener, no concurrent cities. It uses the legacy
MCP session protocol (the city is stateful and lives in one process) and the official Java MCP SDK.
