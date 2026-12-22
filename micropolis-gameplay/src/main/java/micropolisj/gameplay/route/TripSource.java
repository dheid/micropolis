package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.isCommercialZone;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;
import static micropolisj.foundation.map.TileConstants.isResidentialZoneAny;

import java.util.Optional;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.ZoneType;

/** Which zones send trips, and of what type. */
public final class TripSource {

  /** The tiles from the center of a building of nine tiles to its first and last one. */
  private static final int BUILDING_REACH = 4;

  private TripSource() {}

  /** The type of the zone whose trips start from the tile, if it is a part of one. */
  public static Optional<ZoneType> sourceOf(int tile) {
    if (isResidentialZoneAny(tile)) {
      return isHospitalOrChurch(tile) ? Optional.empty() : Optional.of(ZoneType.RESIDENTIAL);
    }
    if (isCommercialZone(tile)) {
      return Optional.of(ZoneType.COMMERCIAL);
    }
    return isIndustrialZone(tile) ? Optional.of(ZoneType.INDUSTRIAL) : Optional.empty();
  }

  /** Hospitals and churches belong to the residential zones but send no trips. */
  private static boolean isHospitalOrChurch(int tile) {
    return Math.abs(tile - TileConstants.HOSPITAL) <= BUILDING_REACH
        || Math.abs(tile - TileConstants.CHURCH) <= BUILDING_REACH;
  }
}
