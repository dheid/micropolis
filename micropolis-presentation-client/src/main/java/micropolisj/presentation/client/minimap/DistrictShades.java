package micropolisj.presentation.client.minimap;

import java.util.ArrayList;
import java.util.List;
import micropolisj.presentation.client.district.Districts;

/**
 * The colors of the districts on the small map: a shade for each tile of a district, dark where its
 * right or lower neighbor is not of the district, so that the borders can be seen without the
 * colors (AGENTS.md 6.4). Tiles of no district, as water and rails, get none and keep their
 * picture.
 */
public final class DistrictShades {
  // the palette of Okabe and Ito for color blind readers (https://jfly.uni-koeln.de/color/),
  // without its dark blue, on which the dark border would hardly show
  private static final List<Integer> COLORS =
      List.of(
          0xffe69f00, // orange
          0xff56b4e9, // sky blue
          0xff009e73, // bluish green
          0xfff0e442, // yellow
          0xffd55e00, // vermillion
          0xffcc79a7); // reddish purple
  private static final int BORDER = 0xff202020;

  private DistrictShades() {}

  /** One section for each tile of a district. */
  public static List<MiniMapShade> shadesOf(Districts districts) {
    List<MiniMapShade> shades = new ArrayList<>();
    for (int y = 0; y < districts.height(); y++) {
      for (int x = 0; x < districts.width(); x++) {
        int number = districts.districtAt(x, y);
        if (number != 0) {
          shades.add(shade(districts, x, y, number));
        }
      }
    }
    return List.copyOf(shades);
  }

  private static MiniMapShade shade(Districts districts, int x, int y, int number) {
    boolean border =
        (x + 1 < districts.width() && districts.districtAt(x + 1, y) != number)
            || (y + 1 < districts.height() && districts.districtAt(x, y + 1) != number);
    int color = border ? BORDER : COLORS.get(number % COLORS.size());
    return new MiniMapShade(x, y, 1, color);
  }
}
