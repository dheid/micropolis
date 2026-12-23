// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Predicate;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.OverlayView;
import micropolisj.presentation.client.tutorial.ZonePlaces;

/** What the maps of the city say where people live. */
final class Homes {

  private Homes() {}

  static List<CityLocation> places(TileView tiles) {
    return ZonePlaces.centersOf(tiles, ZoneType.RESIDENTIAL);
  }

  /** Whether there are homes and all of them are as wanted. */
  static boolean all(TileView tiles, Predicate<CityLocation> wanted) {
    List<CityLocation> homes = places(tiles);
    return !homes.isEmpty() && homes.stream().allMatch(wanted);
  }

  /** Whether there are homes and the map shows at most that much at them, on average. */
  static boolean averageAtMost(TileView tiles, OverlayView map, int most) {
    return average(tiles, map).stream().anyMatch(average -> average <= most);
  }

  /** Whether there are homes and the map shows at least that much at them, on average. */
  static boolean averageAtLeast(TileView tiles, OverlayView map, int least) {
    return average(tiles, map).stream().anyMatch(average -> average >= least);
  }

  private static OptionalDouble average(TileView tiles, OverlayView map) {
    return places(tiles).stream().mapToInt(home -> map.valueAt(home.getX(), home.getY())).average();
  }
}
