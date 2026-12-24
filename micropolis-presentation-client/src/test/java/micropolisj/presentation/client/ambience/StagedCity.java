package micropolisj.presentation.client.ambience;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.CityCenter;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.foundation.view.SpriteView;

/** A city of 120 by 100 tiles that tests build of whole columns, all of one tile at first. */
final class StagedCity implements TileView {
  private static final int COLUMNS = 120;
  private static final int ROWS = 100;

  private final char[] tiles = new char[COLUMNS];
  @Getter private final List<SpriteView> sprites = new ArrayList<>();

  /** The same everywhere. */
  @Setter private int pollution;

  /** The same everywhere. */
  @Setter private int crime;

  /** Puts that tile on all rows of the columns from {@code from} up to but not {@code to}. */
  void build(int tile, int from, int to) {
    Arrays.fill(tiles, from, to, (char) tile);
  }

  void buildEverywhere(int tile) {
    build(tile, 0, COLUMNS);
  }

  MapSource source() {
    OverlayView nothing = new StagedOverlay(() -> 0);
    return new MapSource(
        this,
        new CityOverlays(
            new StagedOverlay(() -> pollution),
            new StagedOverlay(() -> crime),
            nothing,
            nothing,
            nothing,
            nothing,
            nothing,
            nothing,
            new CityCenter() {
              @Override
              public int getCenterX() {
                return 0;
              }

              @Override
              public int getCenterY() {
                return 0;
              }
            }),
        () -> sprites.toArray(new SpriteView[0]),
        new MapEventSource() {
          @Override
          public void subscribe(MapListener listener) {
            // nothing ever happens on this map
          }

          @Override
          public void unsubscribe(MapListener listener) {
            // nobody was subscribed
          }
        },
        () -> WindDirection.EAST);
  }

  @Override
  public int getWidth() {
    return COLUMNS;
  }

  @Override
  public int getHeight() {
    return ROWS;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tiles[xpos];
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return true;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && ypos >= 0 && xpos < COLUMNS && ypos < ROWS;
  }
}
