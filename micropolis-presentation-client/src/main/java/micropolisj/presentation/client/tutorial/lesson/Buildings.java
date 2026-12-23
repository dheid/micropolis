// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/** Where buildings of a kind stand, found by the tile in their middle. */
final class Buildings {

  private Buildings() {}

  static List<CityLocation> centers(TileView tiles, char centerTile) {
    List<CityLocation> centers = new ArrayList<>();
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        if (tiles.getTile(x, y) == centerTile) {
          centers.add(new CityLocation(x, y));
        }
      }
    }
    return centers;
  }

  static boolean anyWithoutPower(TileView tiles, char centerTile) {
    return centers(tiles, centerTile).stream()
        .anyMatch(center -> !tiles.isTilePowered(center.getX(), center.getY()));
  }
}
