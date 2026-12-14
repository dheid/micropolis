// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import static com.google.common.base.Preconditions.checkNotNull;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import lombok.Getter;
import micropolisj.engine.MapListener;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.MapState;
import micropolisj.engine.view.SpriteView;
import micropolisj.gui.platform.PixelArt;
import micropolisj.gui.platform.Spacing;

/** Small map of the whole city with a selectable overlay. */
public final class OverlayMapView extends JComponent implements Scrollable, MapListener {
  /** As wide as the focus ring of a control where the theme names no width of its own. */
  private static final int DEFAULT_FOCUS_RING_WIDTH = 2;

  private static final int TILE_WIDTH = MiniMapTiles.TILE_SIZE;
  private static final int TILE_HEIGHT = MiniMapTiles.TILE_SIZE;
  private final MiniMapTiles tiles;
  private final List<ConnectedView> views = new ArrayList<>();
  private Micropolis engine;
  @Getter private MapState mapState = MapState.ALL;

  // tracked instead of asked, so that a test can show the ring without a window of its own
  private boolean focused;

  public OverlayMapView(Micropolis engine) {
    checkNotNull(engine);
    // JComponent has no accessible context of its own; one lets screen readers name the map.
    accessibleContext = new AccessibleJComponent() {};

    MouseAdapter mouse =
        new MouseAdapter() {
          @Override
          public void mousePressed(MouseEvent e) {
            onMousePressed(e);
          }

          @Override
          public void mouseDragged(MouseEvent e) {
            onMouseDragged(e);
          }

          private void onMousePressed(MouseEvent ev) {
            if (ev.getButton() == MouseEvent.BUTTON1) {
              // the keys that move the view need the focus
              requestFocusInWindow();
              dragViewTo(mapPixel(ev.getPoint()));
            }
          }

          private void onMouseDragged(MouseEvent ev) {
            if ((ev.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == 0) {
              return;
            }

            dragViewTo(mapPixel(ev.getPoint()));
          }
        };
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    // the keys move the view only while this map has the focus, which it also shows
    setFocusable(true);
    addFocusListener(
        new FocusAdapter() {
          @Override
          public void focusGained(FocusEvent event) {
            focused = true;
            repaint();
          }

          @Override
          public void focusLost(FocusEvent event) {
            focused = false;
            repaint();
          }
        });

    setEngine(engine);

    tiles = newTiles();
  }

  private OverlayMapView(Micropolis engine, MiniMapTiles tiles) {
    checkNotNull(engine);
    accessibleContext = new AccessibleJComponent() {};
    this.engine = engine;
    this.tiles = tiles;
  }

  /**
   * A map for one picture: it does not follow the city and, unlike the map of the window, does not
   * compute its center, which would change the simulation.
   */
  public static OverlayMapView still(Micropolis engine) {
    return new OverlayMapView(engine, newTiles());
  }

  private static MiniMapTiles newTiles() {
    return new MiniMapTiles(TileImages.getInstance(TILE_WIDTH, InterpolationMode.NEAREST_NEIGHBOR));
  }

  public void setEngine(Micropolis newEngine) {
    checkNotNull(newEngine);

    if (engine != null) { // old engine
      engine.getMapEvents().removeListener(this);
    }
    engine = newEngine;
    // new engine
    engine.getMapEvents().addListener(this);

    invalidate(); // map size may have changed
    repaint();
    engine.calculateCenterMass();
    dragViewToCityCenter();
  }

  public void setMapState(MapState newState) {
    if (mapState == newState) {
      return;
    }

    mapState = newState;
    repaint();
  }

  @Override
  public Dimension getPreferredSize() {
    Dimension map =
        Spacing.size(
            TILE_WIDTH * engine.getCityMap().getWidth(),
            TILE_HEIGHT * engine.getCityMap().getHeight());
    Insets insets = getInsets();
    return new Dimension(
        insets.left + insets.right + map.width, insets.top + insets.bottom + map.height);
  }

  /** The pixel of the unscaled map at a place on this component. */
  private Point mapPixel(Point place) {
    Insets insets = getInsets();
    return new Point(PixelArt.pixel(place.x - insets.left), PixelArt.pixel(place.y - insets.top));
  }

  @Override
  protected void paintComponent(Graphics g) {
    Insets insets = getInsets();
    Graphics inside = g.create();
    inside.translate(insets.left, insets.top);
    Graphics2D map = PixelArt.graphics(inside);
    paintMap(map);
    map.dispose();
    inside.dispose();
    if (focused) {
      paintFocusRing(g);
    }
  }

  // the focus ring of the theme, because this map paints no border of its own
  private void paintFocusRing(Graphics g) {
    Color ring = UIManager.getColor("Component.focusColor");
    if (ring == null) {
      return;
    }
    int width = Spacing.length(UIManager.getInt("Component.focusWidth"));
    g.setColor(ring);
    for (int inset = 0; inset < Math.max(width, DEFAULT_FOCUS_RING_WIDTH); inset++) {
      g.drawRect(inset, inset, getWidth() - 1 - 2 * inset, getHeight() - 1 - 2 * inset);
    }
  }

  private void paintMap(Graphics g) {
    g.drawImage(tiles.draw(engine, mapState, g.getClipBounds()), 0, 0, null);
    OverlayShading.paint(g, engine, mapState, TILE_WIDTH);
    for (ConnectedView view : views) {
      outline(g, view.shownPart(TILE_WIDTH));
    }
  }

  private static void outline(Graphics g, Rectangle rect) {
    g.setColor(Color.WHITE);
    g.drawRect(rect.x - 2, rect.y - 2, rect.width + 2, rect.height + 2);

    g.setColor(Color.BLACK);
    g.drawRect(rect.x, rect.y, rect.width + 2, rect.height + 2);

    g.setColor(Color.YELLOW);
    g.drawRect(rect.x - 1, rect.y - 1, rect.width + 2, rect.height + 2);
  }

  private void dragViewTo(Point p) {
    if (!views.isEmpty()) {
      views.get(0).centerOn(p, TILE_WIDTH);
    }
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return Spacing.size(120, 120);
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
    return Spacing.length(TILE_WIDTH); // overlay tiles are square: one unit for both directions
  }

  @Override
  public void mapOverlayDataChanged() {
    repaint();
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    // nothing to do
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    Insets insets = getInsets();
    // one pixel more on each side, because an enlarged tile may not end on a whole pixel
    repaint(
        insets.left + Spacing.length(xpos * TILE_WIDTH) - 1,
        insets.top + Spacing.length(ypos * TILE_HEIGHT) - 1,
        Spacing.length(TILE_WIDTH) + 2,
        Spacing.length(TILE_HEIGHT) + 2);
  }

  @Override
  public void wholeMapChanged() {
    repaint();
    engine.calculateCenterMass();
    dragViewToCityCenter();
  }

  private void dragViewToCityCenter() {
    dragViewTo(
        new Point(
            TILE_WIDTH * engine.getOverlays().center().getCenterX() + 1,
            TILE_HEIGHT * engine.getOverlays().center().getCenterY() + 1));
  }

  public void connectView(MicropolisDrawingArea view, JScrollPane scrollPane) {
    ConnectedView cv = new ConnectedView(view, scrollPane, this::repaint);
    views.add(cv);
    repaint();
  }
}
