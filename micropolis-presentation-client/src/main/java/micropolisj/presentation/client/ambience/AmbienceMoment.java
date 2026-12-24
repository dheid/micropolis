package micropolisj.presentation.client.ambience;

import java.util.Set;
import micropolisj.foundation.view.MapSource;

/**
 * What the sources of the ambience look at. It holds a part of the city, so it is read and dropped
 * at once.
 *
 * @param survey what the view shows
 * @param dark whether the map shows the night
 */
record AmbienceMoment(MapSource map, ViewSurvey survey, ZoomRange zoom, boolean dark) {
  private static final Set<TileGroup> DENSE =
      Set.of(
          TileGroup.DENSE_HOMES,
          TileGroup.BUSY_SHOPS,
          TileGroup.HEAVY_INDUSTRY,
          TileGroup.DENSE_TRAFFIC);

  /** The part of the view that dense buildings and roads take in the middle of a large city. */
  private static final float CITY_CENTRE = 0.5f;

  /**
   * How dense the city in view is, from 0 at its edge to 1 in its centre: what tips the mix from
   * birds to traffic.
   */
  double density() {
    return Math.min(1, survey.share(DENSE) / CITY_CENTRE);
  }
}
