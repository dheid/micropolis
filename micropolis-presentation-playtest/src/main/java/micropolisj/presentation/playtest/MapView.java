package micropolisj.presentation.playtest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.playtest.answer.MapSection;

/** The map as rows of text, one character per tile. */
final class MapView {
  private static final int FIRST_TREE = TileConstants.WOODS_LOW;
  private static final int FIRST_RUBBLE = TileConstants.RUBBLE;
  private static final int LAST_WIRE = TileConstants.LASTPOWER;
  private static final int LAST_RAIL = TileConstants.LASTRAIL;
  private static final int FIRST_RESIDENTIAL = 240;

  /** Tiles of one character of the overview, in both directions. */
  private static final int BLOCK = 4;

  private static final String BUILT = "*!f=#-+RCIBr";
  private static final String TERRAIN = ".~t";
  private static final Map<String, String> SYMBOL_NAMES = legend();

  private MapView() {}

  /** The whole map, each block shown as what is built most there, else as its main terrain. */
  static MapSection overview(TileView city) {
    List<String> rows = new ArrayList<>();
    for (int y = 0; y < city.getHeight(); y += BLOCK) {
      rows.add(overviewRow(city, y));
    }
    return new MapSection(0, 0, BLOCK, rows, SYMBOL_NAMES);
  }

  private static String overviewRow(TileView city, int top) {
    StringBuilder row = new StringBuilder();
    for (int x = 0; x < city.getWidth(); x += BLOCK) {
      row.append(blockSymbol(city, x, top));
    }
    return row.toString();
  }

  private static String row(TileView city, int left, int y, int width) {
    StringBuilder row = new StringBuilder();
    for (int x = left; x < left + width; x++) {
      row.append(symbol(city.getTile(x, y)));
    }
    return row.toString();
  }

  private static Map<String, String> legend() {
    Map<String, String> legend = new LinkedHashMap<>();
    legend.put(".", "dirt");
    legend.put("~", "water");
    legend.put("t", "trees");
    legend.put("r", "rubble");
    legend.put("f", "flood");
    legend.put("!", "radiation");
    legend.put("*", "fire");
    legend.put("=", "road");
    legend.put("#", "wide road");
    legend.put("-", "power line");
    legend.put("+", "rail");
    legend.put("R", "residential zone");
    legend.put("C", "commercial zone");
    legend.put("I", "industrial zone");
    legend.put("B", "other building");
    return Collections.unmodifiableMap(legend);
  }

  private static char blockSymbol(TileView city, int left, int top) {
    StringBuilder block = new StringBuilder();
    for (int y = top; y < Math.min(top + BLOCK, city.getHeight()); y++) {
      for (int x = left; x < Math.min(left + BLOCK, city.getWidth()); x++) {
        block.append(symbol(city.getTile(x, y)));
      }
    }
    boolean built = block.chars().anyMatch(c -> BUILT.indexOf(c) >= 0);
    return mostFrequent(block, built ? BUILT : TERRAIN);
  }

  private static char mostFrequent(CharSequence block, String candidates) {
    char best = candidates.charAt(0);
    long bestCount = 0;
    for (int i = 0; i < candidates.length(); i++) {
      char candidate = candidates.charAt(i);
      long count = block.chars().filter(c -> c == candidate).count();
      if (count > bestCount) {
        best = candidate;
        bestCount = count;
      }
    }
    return best;
  }

  static MapSection render(TileView city, int left, int top, int width, int height) {
    List<String> rows = new ArrayList<>();
    for (int y = top; y < top + height; y++) {
      rows.add(row(city, left, y, width));
    }
    return new MapSection(left, top, 1, rows, SYMBOL_NAMES);
  }

  private static char symbol(int tile) {
    if (tile == TileConstants.DIRT) {
      return '.';
    }
    if (tile < FIRST_TREE) {
      return '~';
    }
    if (tile < FIRST_RUBBLE) {
      return 't';
    }
    if (tile < TileConstants.FLOOD) {
      return 'r';
    }
    if (tile < TileConstants.RADTILE) {
      return 'f';
    }
    if (tile < TileConstants.FIRE) {
      return '!';
    }
    if (tile < TileConstants.ROADBASE) {
      return '*';
    }
    return builtSymbol(tile);
  }

  private static char builtSymbol(int tile) {
    if (TileConstants.isWideRoad(tile)) {
      return '#';
    }
    if (tile < TileConstants.POWERBASE) {
      return '=';
    }
    if (tile <= LAST_WIRE) {
      return '-';
    }
    if (tile <= LAST_RAIL) {
      return '+';
    }
    if (tile < FIRST_RESIDENTIAL) {
      return 'B';
    }
    if (tile < TileConstants.COMBASE) {
      return 'R';
    }
    if (tile < TileConstants.INDBASE) {
      return 'C';
    }
    return tile < TileConstants.PORTBASE ? 'I' : 'B';
  }
}
