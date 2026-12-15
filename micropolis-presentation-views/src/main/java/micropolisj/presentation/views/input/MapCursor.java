package micropolisj.presentation.views.input;

import java.awt.Dimension;
import java.awt.Rectangle;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.tool.CursorTools;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/**
 * The tile the keyboard builds on. The arrow keys move it, the view follows it and the apply key
 * begins and finishes the stroke, so that building and querying need no mouse at all.
 */
@RequiredArgsConstructor
public final class MapCursor {

  private final MicropolisDrawingArea map;
  private final CursorTools tools;

  private int x;
  private int y;
  private boolean placed;

  /** Moves the cursor by that many tiles, or shows it first while it is off screen. */
  public void move(int dx, int dy) {
    step(dx, dy);
  }

  /** Moves the cursor by that many screenfuls of the view. */
  public void moveByScreen(int dx, int dy) {
    Rectangle shown = map.getVisibleRect();
    Rectangle tile = map.getTileBounds(0, 0);
    step(dx * (shown.width / tile.width), dy * (shown.height / tile.height));
  }

  /** Shows the cursor where it stands, or in the middle of the view while it is off screen. */
  public void show() {
    if (isOnScreen()) {
      tools.showAt(x, y);
    } else {
      moveTo(middleOfView());
    }
  }

  /** Remembers where the mouse points, so that the keys carry on from there. */
  public void placeAt(CityLocation at) {
    x = at.getX();
    y = at.getY();
    placed = true;
  }

  /**
   * Begins the stroke at the cursor, or applies the one being drawn; while the cursor is off screen
   * it only shows it, so that no key builds where the player cannot see it.
   */
  public void apply() {
    if (!isOnScreen()) {
      show();
      return;
    }
    if (tools.isDrawing()) {
      tools.finishDrawing();
    } else {
      tools.beginAt(x, y);
    }
  }

  private void step(int dx, int dy) {
    if (isOnScreen()) {
      moveTo(new CityLocation(x + dx, y + dy));
    } else {
      moveTo(middleOfView());
    }
  }

  private void moveTo(CityLocation to) {
    Dimension size = map.getMapSize();
    x = Math.clamp(to.getX(), 0, size.width - 1);
    y = Math.clamp(to.getY(), 0, size.height - 1);
    placed = true;
    if (tools.isDrawing()) {
      tools.drawTo(x, y);
    } else {
      tools.showAt(x, y);
    }
    reveal();
  }

  // setting the position moves at once, so there is no animation that "reduce motion" would stop
  private void reveal() {
    Rectangle tile = map.getTileBounds(x, y);
    // a tile of room around the cursor, so that it never sits flush against the edge of the view
    tile.grow(tile.width, tile.height);
    map.scrollRectToVisible(tile);
  }

  private boolean isOnScreen() {
    return placed && map.getVisibleRect().contains(map.getTileBounds(x, y));
  }

  private CityLocation middleOfView() {
    Rectangle shown = map.getVisibleRect();
    return map.getCityLocation(shown.x + shown.width / 2, shown.y + shown.height / 2);
  }
}
