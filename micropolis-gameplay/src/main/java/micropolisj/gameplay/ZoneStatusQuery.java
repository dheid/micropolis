package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.getDescriptionNumber;

import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.view.ZoneQuery;

/** Answers the query tool: what stands on a tile, how its surroundings rate and why. */
final class ZoneStatusQuery implements ZoneQuery {
  private final CityMap map;
  private final OverlayScans scans;
  private final ZoneCauses causes;

  ZoneStatusQuery(CityMap map, OverlayScans scans, DemandView demand) {
    this.map = map;
    this.scans = scans;
    causes = new ZoneCauses(map, scans.getViews(), demand, new PollutionSources(map));
  }

  @Override
  public ZoneStatus statusAt(int xpos, int ypos) {
    ZoneStatus zs = new ZoneStatus();
    zs.setBuilding(getDescriptionNumber(map.getTile(xpos, ypos)));

    int z;
    z = scans.getPopulationDensity(xpos, ypos) / 64 % 4;
    zs.setPopDensity(z + 1);

    z = scans.getLandValue(xpos, ypos);
    z = z < 30 ? 4 : z < 80 ? 5 : z < 150 ? 6 : 7;
    zs.setLandValue(z + 1);

    CityOverlays overlays = scans.getViews();
    z = overlays.crime().valueAt(xpos, ypos) / 64 % 4 + 8;
    zs.setCrimeLevel(z + 1);

    z = Math.max(13, overlays.pollution().valueAt(xpos, ypos) / 64 % 4 + 12);
    zs.setPollution(z + 1);

    z = overlays.growthRate().valueAt(xpos, ypos);
    z = z < 0 ? 16 : z == 0 ? 17 : z <= 100 ? 18 : 19;
    zs.setGrowthRate(z + 1);

    zs.setCauses(causes.causesAt(xpos, ypos));
    return zs;
  }
}
