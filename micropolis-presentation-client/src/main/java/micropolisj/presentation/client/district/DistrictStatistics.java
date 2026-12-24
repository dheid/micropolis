package micropolisj.presentation.client.district;

import java.util.List;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.view.CityOverlays;

/** Compares the districts of a city by the averages of their tiles. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DistrictStatistics {

  /** The averages of all districts, ordered by district number. */
  public static List<DistrictAverages> averagesOf(Districts districts, CityOverlays overlays) {
    int[] tiles = new int[districts.count() + 1];
    int[] populationDensity = new int[tiles.length];
    int[] landValue = new int[tiles.length];
    int[] crime = new int[tiles.length];
    int[] pollution = new int[tiles.length];
    for (int ypos = 0; ypos < districts.height(); ypos++) {
      for (int xpos = 0; xpos < districts.width(); xpos++) {
        int district = districts.districtAt(xpos, ypos);
        tiles[district]++;
        populationDensity[district] += overlays.populationDensity().valueAt(xpos, ypos);
        landValue[district] += overlays.landValue().valueAt(xpos, ypos);
        crime[district] += overlays.crime().valueAt(xpos, ypos);
        pollution[district] += overlays.pollution().valueAt(xpos, ypos);
      }
    }
    // index 0 collects the tiles without a district, which count nowhere
    return IntStream.range(1, tiles.length)
        .mapToObj(district ->
            new DistrictAverages(
                district,
                tiles[district],
                populationDensity[district] / tiles[district],
                landValue[district] / tiles[district],
                crime[district] / tiles[district],
                pollution[district] / tiles[district]))
        .toList();
  }
}
