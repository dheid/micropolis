package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.CityCenter;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.SpriteView;

/** A city of bare land with a river from north to south, which tests change as they need. */
final class DistrictCity implements TileView {
  static final int WIDTH = 20;
  static final int HEIGHT = 10;
  static final int RIVER = 9;

  private final char[][] tiles = new char[HEIGHT][WIDTH];
  private final List<MapListener> listeners = new ArrayList<>();

  DistrictCity() {
    for (char[] row : tiles) {
      Arrays.fill(row, TileConstants.DIRT);
      row[RIVER] = TileConstants.RIVER;
    }
  }

  /** Lays the tile and reports it, as the city does. */
  void lay(int xpos, int ypos, char tile) {
    tiles[ypos][xpos] = tile;
    List.copyOf(listeners).forEach(listener -> listener.tileChanged(xpos, ypos));
  }

  /** The simulation reports its overlays. */
  void report() {
    List.copyOf(listeners).forEach(MapListener::mapOverlayDataChanged);
  }

  /** The whole map is replaced, as after loading. */
  void replaceMap() {
    List.copyOf(listeners).forEach(MapListener::wholeMapChanged);
  }

  @Override
  public int getWidth() {
    return WIDTH;
  }

  @Override
  public int getHeight() {
    return HEIGHT;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tiles[ypos][xpos];
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && ypos >= 0 && xpos < WIDTH && ypos < HEIGHT;
  }

  MapSource source() {
    FixedOverlay overlay = new FixedOverlay(0);
    CityCenter center =
        new CityCenter() {
          @Override
          public int getCenterX() {
            return 0;
          }

          @Override
          public int getCenterY() {
            return 0;
          }
        };
    CityOverlays overlays =
        new CityOverlays(
            overlay, overlay, overlay, overlay, overlay, overlay, overlay, overlay, center);
    MapEventSource events =
        new MapEventSource() {
          @Override
          public void subscribe(MapListener listener) {
            listeners.add(listener);
          }

          @Override
          public void unsubscribe(MapListener listener) {
            listeners.remove(listener);
          }
        };
    return new MapSource(this, overlays, () -> new SpriteView[0], events, () -> WindDirection.EAST);
  }
}
