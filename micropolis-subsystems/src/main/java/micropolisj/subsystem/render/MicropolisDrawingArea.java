// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Objects;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.PlannedTilesView;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteView;
import micropolisj.subsystem.platform.SwingScheduler;
import org.jspecify.annotations.Nullable;

/** The city map with its sprites and the preview of the current tool. */
// The Compose front end will replace this Swing class (docs/MIGRATION.md).
@SuppressWarnings("PMD.TooManyMethods")
public final class MicropolisDrawingArea extends JComponent implements Scrollable, MapListener {
  private static final Dimension PREFERRED_VIEWPORT_SIZE = new Dimension(640, 640);
  private static final int DEFAULT_TILE_SIZE = 16;
  private final MapTileLayer tiles;
  @Getter private InterpolationMode interpolationMode = InterpolationMode.BILINEAR;
  private MapSource m;
  private @Nullable ToolCursor toolCursor;
  private @Nullable PlannedTilesView toolPreview;
  private TileImages tileImages;
  @Getter private int tileWidth;
  private int tileHeight;

  public MicropolisDrawingArea(MapSource city) {
    this(city, new SwingScheduler(Runnable::run));
  }

  MicropolisDrawingArea(MapSource city, Scheduler scheduler) {
    m = city;
    tiles = new MapTileLayer(scheduler, zone -> repaint(getTileBounds(zone.x, zone.y)));
    selectTileSize(DEFAULT_TILE_SIZE);
    m.events().subscribe(this);

    addAncestorListener(
        new AncestorListener() {
          @Override
          public void ancestorAdded(AncestorEvent event) {
            tiles.startBlinking();
          }

          @Override
          public void ancestorRemoved(AncestorEvent event) {
            tiles.stopBlinking();
          }

          @Override
          public void ancestorMoved(AncestorEvent event) {
            // nothing to do
          }
        });
  }

  /** Lets go of the city of a view that is not used any more. */
  public void dispose() {
    m.events().unsubscribe(this);
  }

  public void selectTileSize(int newTileSize) {
    tileImages = TileImages.getInstance(newTileSize, interpolationMode);
    tileWidth = tileImages.getTileWidth();
    tileHeight = tileImages.getTileHeight();
    revalidate();
  }

  /** Switches between smooth (bilinear) and pixel-art (nearest-neighbour) scaling. */
  public void setInterpolationMode(InterpolationMode newMode) {
    checkNotNull(newMode, "newMode");
    if (interpolationMode == newMode) {
      return;
    }
    interpolationMode = newMode;
    if (tileWidth > 0) {
      selectTileSize(tileWidth);
    }
    repaint();
  }

  public CityLocation getCityLocation(int x, int y) {
    return new CityLocation(x / tileWidth, y / tileHeight);
  }

  /** How many tiles the map has across and down. */
  public Dimension getMapSize() {
    return new Dimension(m.tiles().getWidth(), m.tiles().getHeight());
  }

  @Override
  public Dimension getPreferredSize() {
    assert m != null;

    return new Dimension(tileWidth * m.tiles().getWidth(), tileHeight * m.tiles().getHeight());
  }

  public void setCity(MapSource newCity) {
    checkNotNull(newCity);

    if (m != null) { // old engine
      m.events().unsubscribe(this);
    }
    m = newCity;
    // new engine
    m.events().subscribe(this);

    // size may have changed
    invalidate();
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    tiles.paint(g, m.tiles(), tileImages, toolPreview);

    for (SpriteView sprite : m.sprites().get()) {
      if (sprite.isVisible()) {
        MapSprites.draw(g, sprite, tileImages);
      }
    }

    if (toolCursor != null) {
      toolCursor.paint(g, tileWidth, tileHeight);
    }
  }

  /** Frames the tiles in the colors given and crosses out those on which the tool cannot build. */
  public void setToolCursor(CityRect newRect, ToolCursorColors colors, Set<CityLocation> blocked) {
    replaceToolCursor(new ToolCursor(newRect, colors, Set.copyOf(blocked)));
  }

  /** Frames the tiles in the colors given, for example at the keyboard cursor. */
  public void setToolCursor(CityRect newRect, ToolCursorColors colors) {
    replaceToolCursor(new ToolCursor(newRect, colors, Set.of()));
  }

  public void clearToolCursor() {
    replaceToolCursor(null);
  }

  private void replaceToolCursor(@Nullable ToolCursor newCursor) {
    if (Objects.equals(toolCursor, newCursor)) {
      return;
    }

    repaintCursor();
    toolCursor = newCursor;
    repaintCursor();
  }

  private void repaintCursor() {
    if (toolCursor != null) {
      repaint(toolCursor.bounds(tileWidth, tileHeight));
    }
  }

  public void setToolPreview(@Nullable PlannedTilesView newPreview) {
    repaintPreview();
    toolPreview = newPreview;
    repaintPreview();
  }

  private void repaintPreview() {
    if (toolPreview != null) {
      CityRect b = toolPreview.getBounds();
      repaint(
          new Rectangle(
              b.getX() * tileWidth,
              b.getY() * tileHeight,
              b.getWidth() * tileWidth,
              b.getHeight() * tileHeight));
    }
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return new Dimension(PREFERRED_VIEWPORT_SIZE);
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
    return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return false;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    return orientation == SwingConstants.VERTICAL ? tileHeight * 3 : tileWidth * 3;
  }

  public Rectangle getTileBounds(int xpos, int ypos) {
    return new Rectangle(xpos * tileWidth, ypos * tileHeight, tileWidth, tileHeight);
  }

  @Override
  public void mapOverlayDataChanged() {
    // nothing to do
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    repaint(MapSprites.bounds(sprite, sprite.getLastX(), sprite.getLastY(), tileImages));
    repaint(MapSprites.bounds(sprite, sprite.getX(), sprite.getY(), tileImages));
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    repaint(getTileBounds(xpos, ypos));
  }

  @Override
  public void wholeMapChanged() {
    repaint();
  }

  /** Stops the earthquake shake and shows the bolt of unpowered zones without blinking. */
  public void setReducedMotion(boolean reduced) {
    tiles.setReducedMotion(reduced);
    repaint();
  }

  /** Lets the bolt of unpowered zones blink, or shows it steadily without a timer. */
  public void setBlinking(boolean blinking) {
    tiles.setBlinking(blinking);
  }

  public void shake(int i) {
    tiles.shake(i);
    repaint();
  }
}
