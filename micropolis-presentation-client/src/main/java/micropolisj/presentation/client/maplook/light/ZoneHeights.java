package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.INDBASE;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.PORTBASE;
import static micropolisj.foundation.map.TileConstants.RZB;

import java.util.OptionalInt;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * The zones that grow, which rise with their density: the center tiles of one kind lie 9 tiles
 * apart from {@code firstCenter}, a value class after the other with every density in it, so the
 * density of a zone follows from its place in that row. The value class only recolors a zone and
 * does not change its height.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
enum ZoneHeights {
  RESIDENTIAL(RZB, HOSPITAL, /* densities= */ 4, /* lowest= */ 56, /* step= */ 20),
  COMMERCIAL(CZB, INDBASE, /* densities= */ 5, /* lowest= */ 64, /* step= */ 28),
  INDUSTRIAL(IZB, PORTBASE, /* densities= */ 4, /* lowest= */ 56, /* step= */ 24);

  private static final int TILES_PER_ZONE = 9;

  private final int firstCenter;
  private final int end;
  private final int densities;
  private final int lowest;
  private final int step;

  /**
   * The height of the zone whose center is the tile {@code center}; empty for a tile that is the
   * center of no zone that grows (the hospital and the church after the residential zones too).
   */
  static OptionalInt heightOfCenter(int center) {
    for (ZoneHeights zone : values()) {
      if (center >= zone.firstCenter && center < zone.end) {
        return OptionalInt.of(zone.heightOf(center));
      }
    }
    return OptionalInt.empty();
  }

  private int heightOf(int center) {
    return lowest + (center - firstCenter) / TILES_PER_ZONE % densities * step;
  }
}
