package micropolisj.presentation.playtest;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.databind.JsonNode;

/** The city of Berlin that the playtest scripts build, as the answers of a session describe it. */
@RequiredArgsConstructor
final class BerlinMap {

  static final int WIDTH = 120;
  static final int HEIGHT = 100;

  /** The side of the part of the map that one command asks for. */
  static final int SECTION = 40;

  private static final int SECTIONS = WIDTH / SECTION * ((HEIGHT + SECTION - 1) / SECTION);

  /** Road, rail and power line in the answers of the command {@code map}. */
  static final String LINE_SYMBOLS = "=+-";

  /** What a script builds, lines and buildings. */
  static final String BUILT_SYMBOLS = LINE_SYMBOLS + "RCIB";

  private static final char ROAD_SYMBOL = '=';

  /** The distance of the roads around a zone from its centre. */
  private static final int ROAD_DISTANCE = 2;

  private final List<String> answers;
  private final List<Point> zones;

  /** The last line of the session, which sums it up. */
  String summary() {
    return answers.getLast();
  }

  int population() {
    return result(answers.size() - SECTIONS - zones.size() - 2).get("population").asInt();
  }

  List<Point> zonesWithoutRoad() {
    Set<Point> roads = tilesWith(String.valueOf(ROAD_SYMBOL));
    return zones.stream().filter(zone -> !hasRoadAround(zone, roads)).toList();
  }

  List<Point> zonesWithoutPower() {
    int first = answers.size() - SECTIONS - zones.size() - 1;
    return IntStream.range(0, zones.size())
        .filter(i -> !result(first + i).get("powered").asBoolean())
        .mapToObj(zones::get)
        .toList();
  }

  /** Whether a road touches one of the sides of the zone, corners not counted. */
  private static boolean hasRoadAround(Point zone, Set<Point> roads) {
    return IntStream.rangeClosed(-1, 1)
        .anyMatch(i ->
            roads.contains(new Point(zone.x + i, zone.y - ROAD_DISTANCE))
                || roads.contains(new Point(zone.x + i, zone.y + ROAD_DISTANCE))
                || roads.contains(new Point(zone.x - ROAD_DISTANCE, zone.y + i))
                || roads.contains(new Point(zone.x + ROAD_DISTANCE, zone.y + i)));
  }

  private JsonNode result(int answer) {
    return Protocol.JSON.readTree(answers.get(answer)).get("result");
  }

  /** The tiles that the map shows with one of the symbols. */
  Set<Point> tilesWith(String symbols) {
    Set<Point> tiles = new HashSet<>();
    int first = answers.size() - SECTIONS - 1;
    IntStream.range(0, SECTIONS).forEach(section -> addSection(tiles, first, section, symbols));
    return tiles;
  }

  private void addSection(Set<Point> tiles, int first, int section, String symbols) {
    int left = section % (WIDTH / SECTION) * SECTION;
    int top = section / (WIDTH / SECTION) * SECTION;
    JsonNode rows = result(first + section).get("rows");
    IntStream.range(0, rows.size())
        .forEach(y -> addTiles(tiles, rows.get(y).asString(), symbols, new Point(left, top + y)));
  }

  private static void addTiles(Set<Point> tiles, String row, String symbols, Point start) {
    IntStream.range(0, row.length())
        .filter(x -> symbols.indexOf(row.charAt(x)) >= 0)
        .forEach(x -> tiles.add(new Point(start.x + x, start.y)));
  }
}
