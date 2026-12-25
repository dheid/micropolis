package micropolisj.presentation.mcp;

import static com.google.common.base.Preconditions.checkNotNull;

import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/** The MCP tools: each forwards one {@code Playtest} command and returns its answer. */
public final class McpTools {

  private static final ObjectMapper JSON = new ObjectMapper();
  private static final int SUMMARY_LIMIT = 200;
  private static final String SEED = "seed";
  private static final String FILE = "file";
  private static final String TOOL_NAME = "tool";
  private static final String TYPE = "type";
  private static final String INTEGER = "integer";
  private static final String STRING = "string";
  private static final String BOOLEAN = "boolean";
  private static final String STEPS = "steps";

  private McpTools() {}

  /** All tools, bound to one bridge. */
  public static List<SyncToolSpecification> specifications(PlaytestBridge bridge) {
    return List.of(
        tool(
            bridge,
            "new_city",
            "Found a new city with the given seed.",
            schema(Map.of(SEED, schemaType(INTEGER), "difficulty", schemaType(STRING)), SEED),
            request -> command(request, "new", SEED, "difficulty")),
        tool(
            bridge,
            "terrain_city",
            "Found a city on a terrain sketch file with the given seed.",
            schema(Map.of(SEED, schemaType(INTEGER), FILE, schemaType(STRING)), SEED, FILE),
            request -> command(request, "terrain", SEED, FILE)),
        tool(
            bridge,
            "build",
            "Use a tool (ROADS, RESIDENTIAL, COMMERCIAL, INDUSTRIAL, POWERPLANT, WIRE, ...). "
                + "Give toX/toY for a drag.",
            schema(
                Map.of(
                    TOOL_NAME,
                    schemaType(STRING),
                    "x",
                    schemaType(INTEGER),
                    "y",
                    schemaType(INTEGER),
                    "toX",
                    schemaType(INTEGER),
                    "toY",
                    schemaType(INTEGER)),
                TOOL_NAME,
                "x",
                "y"),
            request -> command(request, TOOL_NAME, TOOL_NAME, "x", "y", "toX", "toY")),
        tool(
            bridge,
            "step",
            "Advance the simulation by the given number of steps (16 steps = one week, 768 = one year).",
            schema(Map.of(STEPS, schemaType(INTEGER)), STEPS),
            McpTools::stepCommand),
        tool(
            bridge,
            "observe",
            "Read the city status: date, funds, population, demand, tax, score, problems.",
            schema(Map.of()),
            request -> "{\"command\":\"status\",\"full\":true}"),
        tool(
            bridge,
            "set_funds",
            "Set the funds of a terrain city.",
            schema(Map.of("amount", schemaType(INTEGER)), "amount"),
            request -> command(request, "funds", "amount")),
        tool(
            bridge,
            "set_tax",
            "Set the tax percent.",
            schema(Map.of("percent", schemaType(INTEGER)), "percent"),
            request -> command(request, "tax", "percent")),
        tool(
            bridge,
            "set_option",
            "Enable or disable a city option such as MODERN_MODE.",
            schema(
                Map.of("option", schemaType(STRING), "enabled", schemaType(BOOLEAN)),
                "option",
                "enabled"),
            request -> command(request, "set", "option", "enabled")),
        tool(
            bridge,
            "query",
            "Read one tile of the map.",
            schema(Map.of("x", schemaType(INTEGER), "y", schemaType(INTEGER)), "x", "y"),
            request -> command(request, "query", "x", "y")),
        tool(
            bridge,
            "map_summary",
            "Read the whole map, or a section when x, y, width and height are given.",
            schema(
                Map.of(
                    "x",
                    schemaType(INTEGER),
                    "y",
                    schemaType(INTEGER),
                    "width",
                    schemaType(INTEGER),
                    "height",
                    schemaType(INTEGER))),
            request -> command(request, "map", "x", "y", "width", "height")),
        tool(
            bridge,
            "save_city",
            "Save the city to a file.",
            schema(Map.of(FILE, schemaType(STRING)), FILE),
            request -> command(request, "save", FILE)),
        tool(
            bridge,
            "load_city",
            "Load a city from a file with the given seed.",
            schema(Map.of(SEED, schemaType(INTEGER), FILE, schemaType(STRING)), SEED, FILE),
            request -> command(request, "load", SEED, FILE)));
  }

  private static SyncToolSpecification tool(
      PlaytestBridge bridge,
      String name,
      String description,
      Map<String, Object> inputSchema,
      Function<CallToolRequest, String> command) {
    return SyncToolSpecification.builder()
        .tool(Tool.builder(name, inputSchema).description(description).build())
        .callHandler((exchange, request) -> result(bridge, command.apply(request)))
        .build();
  }

  private static CallToolResult result(PlaytestBridge bridge, String commandJson) {
    JsonNode answer = JSON.readTree(bridge.send(commandJson));
    JsonNode problem = answer.path("problem");
    JsonNode resultNode = answer.path("result");
    return CallToolResult.builder()
        .content(List.of(TextContent.builder(summary(problem, resultNode)).build()))
        .structuredContent(JSON.convertValue(answer, Map.class))
        .isError(!problem.isMissingNode())
        .build();
  }

  private static String summary(JsonNode problem, JsonNode resultNode) {
    if (!problem.isMissingNode()) {
      JsonNode detail = problem.path("detail");
      return "Problem: " + (detail.isMissingNode() ? problem.toString() : detail.asString());
    }
    if (resultNode.has("funds") && resultNode.has("population")) {
      return String.format(
          Locale.ROOT,
          "%s funds=%d population=%d",
          resultNode.path("date").asString(),
          resultNode.path("funds").asInt(),
          resultNode.path("population").asInt());
    }
    String text = resultNode.toString();
    return text.substring(0, Math.min(text.length(), SUMMARY_LIMIT));
  }

  private static String command(CallToolRequest request, String name, String... members) {
    ObjectNode node = baseNode(name);
    Map<String, Object> arguments = request.arguments();
    for (String member : members) {
      Object value = arguments.get(member);
      if (value instanceof Number number) {
        node.put(member, number.longValue());
      } else if (value instanceof Boolean bool) {
        node.put(member, bool);
      } else if (value instanceof String text) {
        node.put(member, text);
      }
    }
    return JSON.writeValueAsString(node);
  }

  // a step without "stops":[] ends early on the first warning
  private static String stepCommand(CallToolRequest request) {
    ObjectNode node = baseNode("step");
    Number steps = (Number) checkNotNull(request.arguments().get(STEPS));
    node.put(STEPS, steps.intValue());
    node.set("stops", JSON.createArrayNode());
    return JSON.writeValueAsString(node);
  }

  private static Map<String, Object> schema(
      Map<String, Map<String, Object>> properties, String... required) {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put(TYPE, "object");
    schema.put("properties", properties);
    if (required.length > 0) {
      schema.put("required", List.of(required));
    }
    return schema;
  }

  private static Map<String, Object> schemaType(String typeName) {
    return Map.of(TYPE, typeName);
  }

  private static ObjectNode baseNode(String name) {
    ObjectNode node = JSON.createObjectNode();
    node.put("command", name);
    return node;
  }
}
