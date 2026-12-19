// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.view;

/**
 * The listener interface for receiving notifications whenever a tile on the city map changes, or
 * when a sprite moves or changes.
 */
public interface MapListener {
  /** Called whenever data for a specific overlay has changed. */
  void mapOverlayDataChanged();

  /** Called when a sprite moves. */
  void spriteMoved(SpriteView sprite);

  /**
   * Called when every tile that loops shows its next image ({@link
   * micropolisj.foundation.map.TileLoops}). The map itself stays as it is, so a view counts the
   * frames.
   */
  void tilesAnimated();

  /** Called when a map tile changes. */
  void tileChanged(int xpos, int ypos);

  /** Called when the entire map should be reread and rendered. */
  void wholeMapChanged();
}
