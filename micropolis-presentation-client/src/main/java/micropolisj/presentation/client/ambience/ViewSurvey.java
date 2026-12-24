package micropolisj.presentation.client.ambience;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.Tiles;
import micropolisj.foundation.view.OverlayView;

/**
 * Counts what the view shows, the tiles in its middle more than those at its edges. A count
 * allocates nothing for a tile, and the survey keeps no part of the city.
 */
final class ViewSurvey {
  /** What a tile at the edge of the view counts, on each axis; one in the middle counts 1. */
  private static final float EDGE_WEIGHT = 0.4f;

  private final Map<TileGroup, GroupCount> counts = new EnumMap<>(TileGroup.class);

  /** The count that each tile number belongs to, so that no tile has to be classified again. */
  private final GroupCount[] countOfTile;

  /** The tiles in view. */
  @Getter private CityRect view = new CityRect();

  private float total;

  ViewSurvey() {
    Arrays.stream(TileGroup.values()).forEach(group -> counts.put(group, new GroupCount()));
    countOfTile =
        IntStream.range(0, Tiles.count())
            .mapToObj(tile -> countOf(TileGroup.fromTile(tile)))
            .toArray(GroupCount[]::new);
  }

  private GroupCount countOf(TileGroup group) {
    return counts.computeIfAbsent(group, any -> new GroupCount());
  }

  /** Counts the tiles of the map in that part of it. */
  void count(TileView tiles, CityRect shown) {
    view = shown;
    counts.values().forEach(GroupCount::reset);
    total = 0;
    int right = Math.min(tiles.getWidth(), shown.getX() + shown.getWidth());
    int bottom = Math.min(tiles.getHeight(), shown.getY() + shown.getHeight());
    for (int y = shown.getY(); y < bottom; y++) {
      float rowWeight = weight(y - shown.getY(), shown.getHeight());
      for (int x = shown.getX(); x < right; x++) {
        float weight = rowWeight * weight(x - shown.getX(), shown.getWidth());
        countOfTile[tiles.getTile(x, y)].add(weight);
        total += weight;
      }
    }
  }

  private static float weight(int at, int length) {
    float half = length / 2f;
    float fromMiddle = Math.abs(at + 0.5f - half) / half;
    return 1 - (1 - EDGE_WEIGHT) * fromMiddle;
  }

  /** Whether there is no view yet, as before the window is laid out. */
  boolean isEmpty() {
    return total == 0;
  }

  /** The part of the view, from 0 to 1, that these groups take together. */
  float share(Set<TileGroup> groups) {
    if (isEmpty()) {
      return 0;
    }
    float weight = 0;
    for (TileGroup group : groups) {
      weight += countOf(group).getWeight();
    }
    return weight / total;
  }

  /** The average of the overlay over the view. */
  float average(OverlayView overlay) {
    int cell = overlay.getCellSize();
    int sum = 0;
    int cells = 0;
    for (int y = view.getY(); y < view.getY() + view.getHeight(); y += cell) {
      for (int x = view.getX(); x < view.getX() + view.getWidth(); x += cell) {
        sum += overlay.valueAt(x, y);
        cells++;
      }
    }
    return cells == 0 ? 0 : (float) sum / cells;
  }

  /** Any tile of these groups in view, each one as likely as the others. */
  Optional<CityLocation> anyPlace(TileView tiles, Set<TileGroup> groups, RandomGenerator random) {
    int found = 0;
    int column = 0;
    int row = 0;
    for (int y = view.getY(); y < view.getY() + view.getHeight(); y++) {
      for (int x = view.getX(); x < view.getX() + view.getWidth(); x++) {
        // every further tile takes the place of the one before with the chance that keeps it fair
        if (isOneOf(groups, tiles.getTile(x, y))) {
          found++;
          if (random.nextInt(found) == 0) {
            column = x;
            row = y;
          }
        }
      }
    }
    return found == 0 ? Optional.empty() : Optional.of(new CityLocation(column, row));
  }

  private boolean isOneOf(Set<TileGroup> groups, int tile) {
    for (TileGroup group : groups) {
      if (countOfTile[tile].equals(countOf(group))) {
        return true;
      }
    }
    return false;
  }

  /** Whether nothing but bare earth is on the whole map, as before a city is generated. */
  static boolean isBlank(TileView tiles) {
    return IntStream.range(0, tiles.getHeight())
        .allMatch(y ->
            IntStream.range(0, tiles.getWidth())
                .allMatch(x -> tiles.getTile(x, y) == TileConstants.DIRT));
  }
}
