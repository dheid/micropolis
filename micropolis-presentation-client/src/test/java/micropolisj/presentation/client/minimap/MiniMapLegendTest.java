package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

class MiniMapLegendTest {
  @Test
  void zoneMapsHaveNoLegend() {
    assertThat(MiniMapLegend.forMap(MapState.RESIDENTIAL)).isEmpty();
  }

  @Test
  void theMapOfPowerHasNoLegend() {
    assertThat(MiniMapLegend.forMap(MapState.POWER_OVERLAY)).isEmpty();
  }

  @Test
  void namesTheEndsOfThePopulationDensity() {
    assertThat(MiniMapLegend.forMap(MapState.POPDEN_OVERLAY))
        .get()
        .extracting(MiniMapLegend::startKey, MiniMapLegend::endKey)
        .containsExactly("legend.sparse", "legend.dense");
  }

  @Test
  void namesTheEndsOfTheTraffic() {
    assertThat(MiniMapLegend.forMap(MapState.TRAFFIC_OVERLAY))
        .get()
        .extracting(MiniMapLegend::startKey, MiniMapLegend::endKey)
        .containsExactly("legend.light", "legend.heavy");
  }

  @Test
  void namesTheEndsOfACoverage() {
    assertThat(MiniMapLegend.forMap(MapState.FIRE_OVERLAY))
        .get()
        .extracting(MiniMapLegend::startKey, MiniMapLegend::endKey)
        .containsExactly("legend.weak", "legend.strong");
  }

  @Test
  void showsTheColorsOfTheLevelsFromLowToHigh() {
    assertThat(MiniMapLegend.forMap(MapState.CRIME_OVERLAY))
        .get()
        .extracting(MiniMapLegend::colors)
        .isEqualTo(List.of(0xffbfbfbf, 0xffffff00, 0xffff7f00, 0xffff0000));
  }

  @Test
  void showsTheColorsOfGrowthFromFallingToRising() {
    assertThat(MiniMapLegend.forMap(MapState.GROWTHRATE_OVERLAY))
        .get()
        .extracting(MiniMapLegend::colors)
        .isEqualTo(List.of(0xffffff00, 0xffff7f00, 0xff007f00, 0xff00e600));
  }
}
