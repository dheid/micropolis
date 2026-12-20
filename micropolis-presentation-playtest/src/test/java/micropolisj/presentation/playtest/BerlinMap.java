package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.awt.Point;
import java.awt.geom.Line2D;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.databind.JsonNode;

/** The city of Berlin that the playtest scripts build, as the answers of a session describe it. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class BerlinMap {

  private static final Path FOLDER = Path.of("src/test/resources/berlin");
  private static final List<String> SCRIPTS = List.of("1990-network.jsonl");

  private static final int WIDTH = 120;
  private static final int HEIGHT = 100;
  private static final int SECTION = 40;

  /** Road, rail and power line in the answers of the command {@code map}. */
  private static final String LINE_SYMBOLS = "=+-";

  /** The course of the Wall (docs/BERLIN.md). */
  private static final List<Point> WALL =
      List.of(
          new Point(63, 0),
          new Point(65, 6),
          new Point(64, 9),
          new Point(58, 15),
          new Point(50, 21),
          new Point(43, 12),
          new Point(37, 25),
          new Point(41, 33),
          new Point(44, 41),
          new Point(44, 52),
          new Point(49, 55),
          new Point(62, 54),
          new Point(73, 57),
          new Point(77, 60),
          new Point(85, 52),
          new Point(99, 62),
          new Point(103, 71),
          new Point(98, 80),
          new Point(110, 91),
          new Point(111, 99));

  private static final double HALF_STRIP = 1.5;

  private final List<String> answers;

  /** Plays the scripts and then asks for the whole map. */
  static BerlinMap play() throws IOException {
    StringBuilder commands = new StringBuilder(32_768);
    for (String script : SCRIPTS) {
      commands.append(Files.readString(FOLDER.resolve(script)));
    }
    for (int y = 0; y < HEIGHT; y += SECTION) {
      for (int x = 0; x < WIDTH; x += SECTION) {
        appendMapCommand(commands, x, y);
      }
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(commands.toString().getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
    return new BerlinMap(out.toString(UTF_8).lines().toList());
  }

  private static void appendMapCommand(StringBuilder commands, int x, int y) {
    commands
        .append("{\"command\":\"map\",\"x\":")
        .append(x)
        .append(",\"y\":")
        .append(y)
        .append(",\"width\":")
        .append(SECTION)
        .append(",\"height\":")
        .append(Math.min(SECTION, HEIGHT - y))
        .append("}\n");
  }

  /** The last line of the session, which sums it up. */
  String summary() {
    return answers.getLast();
  }

  /** The tiles with road, rail or power line. */
  Set<Point> lines() {
    List<String> rows = rows();
    Set<Point> lines = new HashSet<>();
    for (int y = 0; y < rows.size(); y++) {
      for (int x = 0; x < rows.get(y).length(); x++) {
        if (LINE_SYMBOLS.indexOf(rows.get(y).charAt(x)) >= 0) {
          lines.add(new Point(x, y));
        }
      }
    }
    return lines;
  }

  static boolean isOnWallStrip(Point tile) {
    return IntStream.range(1, WALL.size())
        .anyMatch(i ->
            Line2D.ptSegDist(
                    WALL.get(i - 1).x,
                    WALL.get(i - 1).y,
                    WALL.get(i).x,
                    WALL.get(i).y,
                    tile.x,
                    tile.y)
                <= HALF_STRIP);
  }

  /** The groups of neighbouring line tiles. */
  List<Set<Point>> networks() {
    Set<Point> left = lines();
    List<Set<Point>> networks = new ArrayList<>();
    while (!left.isEmpty()) {
      networks.add(takeNetwork(left, left.iterator().next()));
    }
    return networks;
  }

  /** Removes the tiles connected to {@code start} from {@code left} and returns them. */
  private static Set<Point> takeNetwork(Set<Point> left, Point start) {
    Set<Point> network = new HashSet<>();
    Deque<Point> open = new ArrayDeque<>(List.of(start));
    while (!open.isEmpty()) {
      Point tile = open.pop();
      if (left.remove(tile)) {
        network.add(tile);
        addNeighbours(open, tile);
      }
    }
    return network;
  }

  private static void addNeighbours(Deque<Point> open, Point tile) {
    open.add(new Point(tile.x + 1, tile.y));
    open.add(new Point(tile.x - 1, tile.y));
    open.add(new Point(tile.x, tile.y + 1));
    open.add(new Point(tile.x, tile.y - 1));
  }

  private List<String> rows() {
    int sections = (WIDTH / SECTION) * ((HEIGHT + SECTION - 1) / SECTION);
    List<String> maps = answers.subList(answers.size() - 1 - sections, answers.size() - 1);
    List<StringBuilder> rows =
        IntStream.range(0, HEIGHT).mapToObj(y -> new StringBuilder()).toList();
    for (int section = 0; section < maps.size(); section++) {
      int top = section / (WIDTH / SECTION) * SECTION;
      JsonNode lines = Protocol.JSON.readTree(maps.get(section)).get("result").get("rows");
      for (int y = 0; y < lines.size(); y++) {
        rows.get(top + y).append(lines.get(y).asString());
      }
    }
    return rows.stream().map(StringBuilder::toString).toList();
  }
}
