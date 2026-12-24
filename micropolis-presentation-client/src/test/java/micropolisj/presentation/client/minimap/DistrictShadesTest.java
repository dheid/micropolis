package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.district.Districts;
import org.junit.jupiter.api.Test;

class DistrictShadesTest {
  private static final int BORDER = 0xff202020;
  private static final int LEFT_BANK = DistrictCity.RIVER - 1;
  private static final int RIGHT_BANK = DistrictCity.RIVER + 1;

  private final List<MiniMapShade> shades =
      DistrictShades.shadesOf(Districts.divide(new DistrictCity()));

  private List<MiniMapShade> column(int x) {
    return shades.stream().filter(shade -> shade.x() == x).toList();
  }

  @Test
  void drawsTheBorderOfTheDistrictAlongTheRiver() {
    assertThat(column(LEFT_BANK))
        .hasSize(DistrictCity.HEIGHT)
        .allMatch(shade -> shade.argb() == BORDER);
  }

  @Test
  void shadesTheDistrictsOnBothBanksDifferently() {
    assertThat(List.of(column(0), column(RIGHT_BANK)))
        .extracting(tiles -> tiles.stream().map(MiniMapShade::argb).findFirst().orElse(0))
        .containsExactly(0xff56b4e9, 0xff009e73);
  }

  @Test
  void leavesTheRiverAsItIs() {
    assertThat(shades).isNotEmpty().noneMatch(shade -> shade.x() == DistrictCity.RIVER);
  }

  @Test
  void drawsNoBorderAtTheEdgeOfTheMap() {
    assertThat(column(DistrictCity.WIDTH - 1))
        .hasSize(DistrictCity.HEIGHT)
        .noneMatch(shade -> shade.argb() == BORDER);
  }
}
