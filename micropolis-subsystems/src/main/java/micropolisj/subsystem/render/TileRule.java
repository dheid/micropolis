// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import java.awt.image.BufferedImage;
import micropolisj.foundation.view.MapSource;

/** How a map state of the small map shows a tile. */
@FunctionalInterface
interface TileRule {
  /** The tile to paint at this place, or a negative number if the rule has drawn it itself. */
  int shownTile(BufferedImage img, MapSource city, int x, int y, int tile);
}
