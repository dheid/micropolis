package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.RESCLR;

/**
 * A city with a coal power plant, one line of two tiles and four zones side by side, so that the
 * line is a weak point whose middle is at {@code (6, ROW)}.
 */
final class PowerCity {
  static final int ROW = 5;
  private static final int ZONE_SIZE = 3;
  private static final int PLANT_SIZE = 4;

  private PowerCity() {}

  static DistrictCity build() {
    DistrictCity city = new DistrictCity();
    building(city, 2, POWERPLANT, PLANT_SIZE);
    city.lay(5, ROW, LHPOWER);
    city.lay(6, ROW, LHPOWER);
    for (int center = 8; center <= 17; center += ZONE_SIZE) {
      building(city, center, RESCLR, ZONE_SIZE);
    }
    return city;
  }

  private static void building(DistrictCity city, int centerX, char center, int size) {
    char corner = (char) (center - size - 1);
    for (int index = 0; index < size * size; index++) {
      city.lay(centerX - 1 + index % size, ROW - 1 + index / size, (char) (corner + index));
    }
  }
}
