package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.OptionalInt;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The empty zones, to which a destroyed residential, commercial or industrial zone goes back. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmptyZones {

  /**
   * The center of the empty zone that stands on the land of a zone center: residential (hospital
   * and church included), commercial or industrial; nothing for every other tile.
   */
  public static OptionalInt centerFor(int tile) {
    if (!isZoneCenter(tile)) {
      return OptionalInt.empty();
    }
    if (isResidentialZoneAny(tile)) {
      return OptionalInt.of(RESCLR);
    }
    if (isCommercialZone(tile)) {
      return OptionalInt.of(COMCLR);
    }
    return isIndustrialZone(tile) ? OptionalInt.of(INDCLR) : OptionalInt.empty();
  }

  /** Whether the tile is the center of an empty zone. */
  public static boolean isEmptyCenter(int tile) {
    return tile == RESCLR || tile == COMCLR || tile == INDCLR;
  }
}
