// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.BRWV;
import static micropolisj.foundation.map.TileConstants.HBRDG0;
import static micropolisj.foundation.map.TileConstants.HBRDG1;
import static micropolisj.foundation.map.TileConstants.HBRDG2;
import static micropolisj.foundation.map.TileConstants.HBRDG3;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.VBRDG0;
import static micropolisj.foundation.map.TileConstants.VBRDG1;
import static micropolisj.foundation.map.TileConstants.VBRDG2;
import static micropolisj.foundation.map.TileConstants.VBRDG3;
import static micropolisj.foundation.map.TileConstants.VBRIDGE;

import com.google.common.primitives.ImmutableIntArray;
import lombok.RequiredArgsConstructor;

/**
 * The tiles of a draw bridge that change when it opens or closes, for each direction of the road:
 * their offsets from the bridge tile and their closed and open tiles.
 */
@RequiredArgsConstructor
enum BridgeAxis {
  HORIZONTAL(
      ImmutableIntArray.of(-2, 2, -2, -1, 0, 1, 2),
      ImmutableIntArray.of(-1, -1, 0, 0, 0, 0, 0),
      String.valueOf(new char[] {RIVER, RIVER, HBRIDGE, HBRIDGE, HBRIDGE, HBRIDGE, HBRIDGE}),
      String.valueOf(new char[] {HBRDG1, HBRDG3, HBRDG0, RIVER, BRWH, RIVER, HBRDG2})),
  VERTICAL(
      ImmutableIntArray.of(0, 1, 0, 0, 0, 0, 1),
      ImmutableIntArray.of(-2, -2, -1, 0, 1, 2, 2),
      String.valueOf(new char[] {VBRIDGE, RIVER, VBRIDGE, VBRIDGE, VBRIDGE, VBRIDGE, RIVER}),
      String.valueOf(new char[] {VBRDG0, VBRDG1, RIVER, BRWV, RIVER, VBRDG2, VBRDG3}));

  private final ImmutableIntArray columnOffsets;
  private final ImmutableIntArray rowOffsets;

  // Strings hold the tiles as immutable characters without boxing them.
  private final String closed;
  private final String open;

  int size() {
    return columnOffsets.length();
  }

  int columnOffset(int index) {
    return columnOffsets.get(index);
  }

  int rowOffset(int index) {
    return rowOffsets.get(index);
  }

  /** The tile at the index when the bridge is open or closed. */
  char tile(int index, boolean opened) {
    return opened ? open.charAt(index) : closed.charAt(index);
  }
}
