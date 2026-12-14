// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/** The large map shown in a scroll pane, whose visible part the small map marks and moves. */
final class ConnectedView implements ChangeListener {
  private final MicropolisDrawingArea view;
  private final JScrollPane scrollPane;
  private final Runnable onScroll;

  ConnectedView(MicropolisDrawingArea view, JScrollPane scrollPane, Runnable onScroll) {
    this.view = view;
    this.scrollPane = scrollPane;
    this.onScroll = onScroll;
    scrollPane.getViewport().addChangeListener(this);
  }

  /** The visible part of the large map in pixels of a map with tiles of the given size. */
  Rectangle shownPart(int tileSize) {
    Rectangle rect = scrollPane.getViewport().getViewRect();
    return new Rectangle(
        rect.x * tileSize / view.getTileWidth(),
        rect.y * tileSize / view.getTileWidth(),
        rect.width * tileSize / view.getTileWidth(),
        rect.height * tileSize / view.getTileWidth());
  }

  /** Scrolls the large map to a place given in pixels of a map with tiles of the given size. */
  void centerOn(Point place, int tileSize) {
    JViewport viewport = scrollPane.getViewport();
    Dimension extent = viewport.getExtentSize();
    Dimension mapSize = viewport.getViewSize();

    int x = place.x * view.getTileWidth() / tileSize - extent.width / 2;
    int y = place.y * view.getTileWidth() / tileSize - extent.height / 2;
    viewport.setViewPosition(
        new Point(
            Math.max(0, Math.min(x, mapSize.width - extent.width)),
            Math.max(0, Math.min(y, mapSize.height - extent.height))));
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    onScroll.run();
  }
}
