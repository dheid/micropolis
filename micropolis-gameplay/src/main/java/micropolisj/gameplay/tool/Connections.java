// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.tool;

/** Reshapes roads, rails and wires after the tiles around them changed. */
final class Connections {
  private Connections() {}

  /** Reshapes the tile at the origin of {@code eff} and its four neighbors. */
  static void fixZone(ToolContext eff) {
    fixSingle(eff);

    // "fix" the cells to the north, west, east, and south
    fixSingle(new TranslatedToolEffect(eff, 0, -1));
    fixSingle(new TranslatedToolEffect(eff, -1, 0));
    fixSingle(new TranslatedToolEffect(eff, 1, 0));
    fixSingle(new TranslatedToolEffect(eff, 0, 1));
  }

  /** Reshapes the tiles along the edge of the area starting at the origin of {@code eff}. */
  static void fixBorder(ToolContext eff, int width, int height) {
    for (int x = 0; x < width; x++) {
      fixZoneAt(eff, x, 0);
      fixZoneAt(eff, x, height - 1);
    }
    for (int y = 1; y < height - 1; y++) {
      fixZoneAt(eff, 0, y);
      fixZoneAt(eff, width - 1, y);
    }
  }

  private static void fixZoneAt(ToolContext eff, int x, int y) {
    fixZone(new TranslatedToolEffect(eff, x, y));
  }

  private static void fixSingle(ToolContext eff) {
    int tile = eff.getTile(0, 0);
    for (LineNetwork network : LineNetwork.values()) {
      if (network.covers(tile)) {
        eff.setTile(0, 0, network.connect(eff));
        return;
      }
    }
  }
}
