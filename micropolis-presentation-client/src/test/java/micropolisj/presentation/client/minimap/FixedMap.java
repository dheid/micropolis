package micropolisj.presentation.client.minimap;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.foundation.view.CityCenter;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapEventSource;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.foundation.view.SpriteView;

/** A small city of one tile and one overlay value everywhere, which tests change as they need. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class FixedMap {
  private final char tile;
  private final boolean powered;
  private final int value;

  static MapSource uniform(char tile) {
    return new FixedMap(tile, /* powered= */ false, 0).source();
  }

  static MapSource shadedBy(int value) {
    return new FixedMap((char) 0, /* powered= */ false, value).source();
  }

  static MapSource measured(char tile, int value) {
    return new FixedMap(tile, /* powered= */ false, value).source();
  }

  static MapSource poweredOrNot(char tile, boolean powered) {
    return new FixedMap(tile, powered, 0).source();
  }

  MapSource source() {
    OverlayView overlay = new FixedOverlay(value);
    CityCenter center =
        new CityCenter() {
          @Override
          public int getCenterX() {
            return 3;
          }

          @Override
          public int getCenterY() {
            return 2;
          }
        };
    CityOverlays overlays =
        new CityOverlays(
            overlay, overlay, overlay, overlay, overlay, overlay, overlay, overlay, center);
    MapEventSource events =
        new MapEventSource() {
          @Override
          public void subscribe(MapListener listener) {
            // nothing changes
          }

          @Override
          public void unsubscribe(MapListener listener) {
            // nothing changes
          }
        };
    return new MapSource(
        new FixedTiles(tile, powered),
        overlays,
        () -> new SpriteView[0],
        events,
        () -> WindDirection.EAST);
  }
}
