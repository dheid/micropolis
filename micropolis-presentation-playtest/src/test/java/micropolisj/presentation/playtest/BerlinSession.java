package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.awt.Point;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import micropolisj.presentation.playtest.protocol.Protocol;

/** Plays the scripts that build Berlin, then two years, and asks for the city. */
final class BerlinSession {

  private static final Path FOLDER = Path.of("src/test/resources/berlin");

  private static final Set<String> ZONE_TOOLS = Set.of("RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL");

  private static final int STEPS = 1536;

  private BerlinSession() {}

  static BerlinMap play(String... scripts) throws IOException {
    StringBuilder commands = new StringBuilder(65_536);
    for (String script : scripts) {
      commands.append(Files.readString(FOLDER.resolve(script)));
    }
    List<Point> zones = zonesOf(commands.toString());
    // disasters would destroy what the checks look for
    commands
        .append(
            "{\"command\":\"set\",\"option\":\"DISASTERS\",\"enabled\":false}\n{\"command\":\"step\",\"steps\":")
        .append(STEPS)
        .append(",\"stops\":[]}\n{\"command\":\"status\",\"full\":true}\n");
    zones.forEach(zone -> appendQuery(commands, zone));
    for (int y = 0; y < BerlinMap.HEIGHT; y += BerlinMap.SECTION) {
      for (int x = 0; x < BerlinMap.WIDTH; x += BerlinMap.SECTION) {
        appendMapCommand(commands, x, y);
      }
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(commands.toString().getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
    return new BerlinMap(out.toString(UTF_8).lines().toList(), zones);
  }

  /** The centres of the zones that the commands build one by one. */
  private static List<Point> zonesOf(String commands) {
    return commands
        .lines()
        .map(Protocol.JSON::readTree)
        .filter(
            command -> command.has("tool") && ZONE_TOOLS.contains(command.get("tool").asString()))
        .map(command -> new Point(command.get("x").asInt(), command.get("y").asInt()))
        .toList();
  }

  private static void appendQuery(StringBuilder commands, Point tile) {
    commands
        .append("{\"command\":\"query\",\"x\":")
        .append(tile.x)
        .append(",\"y\":")
        .append(tile.y)
        .append("}\n");
  }

  private static void appendMapCommand(StringBuilder commands, int x, int y) {
    commands
        .append("{\"command\":\"map\",\"x\":")
        .append(x)
        .append(",\"y\":")
        .append(y)
        .append(",\"width\":")
        .append(BerlinMap.SECTION)
        .append(",\"height\":")
        .append(Math.min(BerlinMap.SECTION, BerlinMap.HEIGHT - y))
        .append("}\n");
  }
}
