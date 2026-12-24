package micropolisj.presentation.client.ambience;

import java.util.Arrays;
import lombok.RequiredArgsConstructor;

/** What a part of a city consists of, column by column and repeated all over the map. */
@RequiredArgsConstructor
enum StagedDistrict {
  VILLAGE_EDGE("37 37 37 249 80 37 37 249 0 0"),
  HOMES("249 265 249 80 249 249 265 249 249 249"),
  DENSE_CENTRE("283 144 463 463 80 283 463 463 144 283"),
  INDUSTRY("643 643 643 643 144 643 643 643 643 643"),
  /** A bit of everything. */
  MIXED("643 625 463 144 10 750 80 283 37 249");

  private final String tiles;

  void buildIn(StagedCity city) {
    int[] pattern = Arrays.stream(tiles.split(" ")).mapToInt(Integer::parseInt).toArray();
    for (int column = 0; column < city.getWidth(); column++) {
      city.build(pattern[column % pattern.length], column, column + 1);
    }
  }
}
