// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.engine.map.TileConstants.CLEAR;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.LOMASK;
import static micropolisj.engine.map.TileConstants.isCommercialZone;
import static micropolisj.engine.map.TileConstants.isConductive;
import static micropolisj.engine.map.TileConstants.isConstructed;
import static micropolisj.engine.map.TileConstants.isIndustrialZone;
import static micropolisj.engine.map.TileConstants.isRailAny;
import static micropolisj.engine.map.TileConstants.isResidentialZoneAny;
import static micropolisj.engine.map.TileConstants.isRoadAny;
import static micropolisj.engine.map.TileConstants.isZoneAny;
import static micropolisj.engine.map.TileConstants.isZoneCenter;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import lombok.Getter;
import micropolisj.engine.MapListener;
import micropolisj.engine.Micropolis;
import micropolisj.engine.OverlayView;
import micropolisj.engine.Sprite;
import micropolisj.engine.map.MapState;
import micropolisj.gui.platform.PixelArt;
import micropolisj.gui.platform.Spacing;
import org.jspecify.annotations.Nullable;

/** Small map of the whole city with a selectable overlay. */
public final class OverlayMapView extends JComponent implements Scrollable, MapListener {
  private static final int TILE_WIDTH = 3;
  private static final int TILE_HEIGHT = 3;
  private static final Color VAL_LOW = new Color(0xbfbfbf);
  private static final Color VAL_MEDIUM = new Color(0xffff00);
  private static final Color VAL_HIGH = new Color(0xff7f00);
  private static final Color VAL_VERYHIGH = new Color(0xff0000);
  private static final Color VAL_PLUS = new Color(0x007f00);
  private static final Color VAL_VERYPLUS = new Color(0x00e600);
  private static final Color VAL_MINUS = new Color(0xff7f00);
  private static final Color VAL_VERYMINUS = new Color(0xffff00);
  // written straight into ARGB images, so the alpha byte makes them visible
  private static final int UNPOWERED = 0xff6666e6; // lightblue
  private static final int POWERED = 0xffff0000; // red
  private static final int CONDUCTIVE = 0xffbfbfbf; // lightgray
  private final TileImages tileImages;
  private final ArrayList<ConnectedView> views = new ArrayList<>();
  private Micropolis engine;
  @Getter private MapState mapState = MapState.ALL;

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

    setEngine(engine);

    tileImages = TileImages.getInstance(TILE_WIDTH, InterpolationMode.NEAREST_NEIGHBOR);
  }

  private OverlayMapView(Micropolis engine, TileImages images) {
    this.engine = engine;
    tileImages = images;
  }

  /**
   * A map for one picture: it does not follow the city and, unlike the map of the window, does not
   * compute its center, which would change the simulation.
   */
  public static OverlayMapView still(Micropolis engine) {
    return new OverlayMapView(
        engine, TileImages.getInstance(TILE_WIDTH, InterpolationMode.NEAREST_NEIGHBOR));
  }

  private static @Nullable Color getCI(int x) {
    if (x < 50) {
      return null;
    } else if (x < 100) {
      return VAL_LOW;
    } else if (x < 150) {
      return VAL_MEDIUM;
    } else if (x < 200) {
      return VAL_HIGH;
    } else {
      return VAL_VERYHIGH;
    }
  }

  private static @Nullable Color getRateOfGrowthColor(int x) {
    if (x > 100) {
      return VAL_VERYPLUS;
    } else if (x > 20) {
      return VAL_PLUS;
    } else if (x < -100) {
      return VAL_VERYMINUS;
    } else if (x < -20) {
      return VAL_MINUS;
    } else {
      return null;
    }
  }

  private static void maybeDrawRect(
      Graphics gr, @Nullable Color col, int x, int y, int width, int height) {
    if (col != null) {
      gr.setColor(col);
      gr.fillRect(x, y, width, height);
    }
  }

  private int checkPower(BufferedImage img, int x, int y, int rawTile) {
    int pix;

    if ((rawTile & LOMASK) <= 63) {
      return rawTile & LOMASK;
    } else if (isZoneCenter(rawTile)) {
      // zone
      pix = engine.isTilePowered(x, y) ? POWERED : UNPOWERED;
    } else if (isConductive(rawTile)) {
      pix = CONDUCTIVE;
    } else {
      return DIRT;
    }

    for (int yy = 0; yy < TILE_HEIGHT; yy++) {
      for (int xx = 0; xx < TILE_WIDTH; xx++) {
        img.setRGB(x * TILE_WIDTH + xx, y * TILE_HEIGHT + yy, pix);
      }
    }
    return -1; // this special value tells caller to skip the tile bitblt,
    // since it was performed here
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
    Dimension map = Spacing.size(TILE_WIDTH * engine.getWidth(), TILE_HEIGHT * engine.getHeight());
    Insets insets = getInsets();
    return new Dimension(
        insets.left + insets.right + map.width, insets.top + insets.bottom + map.height);
  }

  /** The pixel of the unscaled map at a place on this component. */
  private Point mapPixel(Point place) {
    Insets insets = getInsets();
    return new Point(PixelArt.pixel(place.x - insets.left), PixelArt.pixel(place.y - insets.top));
  }

  private void drawPollutionMap(Graphics gr) {
    OverlayView map = engine.getOverlays().pollution();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getCI(10 + map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private void drawCrimeMap(Graphics gr) {
    OverlayView map = engine.getOverlays().crime();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getCI(map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private void drawPopDensity(Graphics gr) {
    OverlayView map = engine.getOverlays().populationDensity();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getCI(map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private void drawRateOfGrowth(Graphics gr) {
    OverlayView map = engine.getOverlays().growthRate();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getRateOfGrowthColor(map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private void drawFireRadius(Graphics gr) {
    OverlayView map = engine.getOverlays().fireCoverage();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getCI(map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private void drawPoliceRadius(Graphics gr) {
    OverlayView map = engine.getOverlays().policeCoverage();
    int size = map.getCellSize() * TILE_WIDTH;

    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        maybeDrawRect(gr, getCI(map.cellAt(x, y)), x * size, y * size, size, size);
      }
    }
  }

  private int checkLandValueOverlay(BufferedImage img, int xpos, int ypos, int tile) {
    int v = engine.getLandValue(xpos, ypos);
    Color c = getCI(v);
    if (c == null) {
      return tile;
    }

    int pix = c.getRGB();
    for (int yy = 0; yy < TILE_HEIGHT; yy++) {
      for (int xx = 0; xx < TILE_WIDTH; xx++) {
        img.setRGB(xpos * TILE_WIDTH + xx, ypos * TILE_HEIGHT + yy, pix);
      }
    }
    return CLEAR;
  }

  private int checkTrafficOverlay(BufferedImage img, int xpos, int ypos, int tile) {
    int d = engine.getTrafficDensity(xpos, ypos);
    Color c = getCI(d);
    if (c == null) {
      return tile;
    }

    int pix = c.getRGB();
    for (int yy = 0; yy < TILE_HEIGHT; yy++) {
      for (int xx = 0; xx < TILE_WIDTH; xx++) {
        img.setRGB(xpos * TILE_WIDTH + xx, ypos * TILE_HEIGHT + yy, pix);
      }
    }
    return CLEAR;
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
  }

  private void paintMap(Graphics g) {
    int width = engine.getWidth();
    int height = engine.getHeight();

    BufferedImage img =
        new BufferedImage(width * TILE_WIDTH, height * TILE_HEIGHT, BufferedImage.TYPE_INT_ARGB);

    Rectangle clipRect = g.getClipBounds();
    int minX = Math.max(0, clipRect.x / TILE_WIDTH);
    int minY = Math.max(0, clipRect.y / TILE_HEIGHT);
    int maxX = Math.min(width, 1 + (clipRect.x + clipRect.width - 1) / TILE_WIDTH);
    int maxY = Math.min(height, 1 + (clipRect.y + clipRect.height - 1) / TILE_HEIGHT);

    for (int y = minY; y < maxY; y++) {
      for (int x = minX; x < maxX; x++) {
        int tile = shownTile(img, x, y);

        // tile == -1 means it's already been drawn
        // in the checkPower function

        if (tile != -1) {
          paintTile(img, x, y, tile);
        }
      }
    }

    g.drawImage(img, 0, 0, null);

    switch (mapState) {
      case POLICE_OVERLAY -> drawPoliceRadius(g);
      case FIRE_OVERLAY -> drawFireRadius(g);
      case CRIME_OVERLAY -> drawCrimeMap(g);
      case POLLUTE_OVERLAY -> drawPollutionMap(g);
      case GROWTHRATE_OVERLAY -> drawRateOfGrowth(g);
      case POPDEN_OVERLAY -> drawPopDensity(g);
      case ALL,
          RESIDENTIAL,
          COMMERCIAL,
          INDUSTRIAL,
          TRANSPORT,
          LANDVALUE_OVERLAY,
          TRAFFIC_OVERLAY,
          POWER_OVERLAY -> {
        // drawn tile by tile
      }
    }

    for (ConnectedView cv : views) {
      Rectangle rect = getViewRect(cv);
      g.setColor(Color.WHITE);
      g.drawRect(rect.x - 2, rect.y - 2, rect.width + 2, rect.height + 2);

      g.setColor(Color.BLACK);
      g.drawRect(rect.x, rect.y, rect.width + 2, rect.height + 2);

      g.setColor(Color.YELLOW);
      g.drawRect(rect.x - 1, rect.y - 1, rect.width + 2, rect.height + 2);
    }
  }

  /** The tile to paint at this place in the current map state, -1 if it is already drawn. */
  private int shownTile(BufferedImage img, int x, int y) {
    int tile = engine.getTile(x, y);
    return switch (mapState) {
      case RESIDENTIAL -> isZoneAny(tile) && !isResidentialZoneAny(tile) ? DIRT : tile;
      case COMMERCIAL -> isZoneAny(tile) && !isCommercialZone(tile) ? DIRT : tile;
      case INDUSTRIAL -> isZoneAny(tile) && !isIndustrialZone(tile) ? DIRT : tile;
      case TRANSPORT -> withoutBuildings(tile);
      case TRAFFIC_OVERLAY -> checkTrafficOverlay(img, x, y, withoutBuildings(tile));
      case POWER_OVERLAY -> checkPower(img, x, y, engine.getTile(x, y));
      case LANDVALUE_OVERLAY -> checkLandValueOverlay(img, x, y, tile);
      case ALL,
          POPDEN_OVERLAY,
          GROWTHRATE_OVERLAY,
          CRIME_OVERLAY,
          POLLUTE_OVERLAY,
          FIRE_OVERLAY,
          POLICE_OVERLAY ->
          tile;
    };
  }

  private static int withoutBuildings(int tile) {
    return isConstructed(tile) && !isRoadAny(tile) && !isRailAny(tile) ? DIRT : tile;
  }

  private void paintTile(BufferedImage img, int x, int y, int tile) {
    assert tile >= 0;
    BufferedImage tileImage = tileImages.getTileImage(tile);

    for (int yy = 0; yy < TILE_HEIGHT; yy++) {
      for (int xx = 0; xx < TILE_WIDTH; xx++) {
        img.setRGB(x * TILE_WIDTH + xx, y * TILE_HEIGHT + yy, tileImage.getRGB(xx, yy));
      }
    }
  }

  private static Rectangle getViewRect(ConnectedView cv) {
    Rectangle rawRect = cv.getScrollPane().getViewport().getViewRect();
    return new Rectangle(
        rawRect.x * 3 / cv.getView().getTileWidth(),
        rawRect.y * 3 / cv.getView().getTileWidth(),
        rawRect.width * 3 / cv.getView().getTileWidth(),
        rawRect.height * 3 / cv.getView().getTileWidth());
  }

  private void dragViewTo(Point p) {
    if (views.isEmpty()) {
      return;
    }

    ConnectedView cv = views.get(0);
    Dimension d = cv.getScrollPane().getViewport().getExtentSize();
    Dimension mapSize = cv.getScrollPane().getViewport().getViewSize();

    Point np =
        new Point(
            p.x * cv.getView().getTileWidth() / 3 - d.width / 2,
            p.y * cv.getView().getTileWidth() / 3 - d.height / 2);
    np.x = Math.max(0, Math.min(np.x, mapSize.width - d.width));
    np.y = Math.max(0, Math.min(np.y, mapSize.height - d.height));

    cv.getScrollPane().getViewport().setViewPosition(np);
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
  public void spriteMoved(Sprite sprite) {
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
            TILE_WIDTH * engine.getCenterMassX() + 1, TILE_HEIGHT * engine.getCenterMassY() + 1));
  }

  public void connectView(MicropolisDrawingArea view, JScrollPane scrollPane) {
    ConnectedView cv = new ConnectedView(view, scrollPane, this::repaint);
    views.add(cv);
    repaint();
  }
}
