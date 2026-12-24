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
  void hatchesTheFallingHalfOfTheLegendOfChange() {
    assertThat(MiniMapLegend.forMap(MapState.LANDVALUE_CHANGE_OVERLAY))
        .contains(
            new MiniMapLegend(
                "legend.falling",
                "legend.rising",
                List.of(0xffd9660a, 0xffffc27a, 0xff8ab8ff, 0xff1746b8),
                MiniMapHatching.FIRST_HALF));
  }

  @Test
  void hatchesTheRisingHalfOfTheLegendOfCrimeChange() {
    assertThat(MiniMapLegend.forMap(MapState.CRIME_CHANGE_OVERLAY))
        .contains(
            new MiniMapLegend(
                "legend.falling",
                "legend.rising",
                List.of(0xff1746b8, 0xff8ab8ff, 0xffffc27a, 0xffd9660a),
                MiniMapHatching.SECOND_HALF));
  }

  @Test
  void hatchesTheRisingHalfOfTheLegendOfPollutionChange() {
    assertThat(MiniMapLegend.forMap(MapState.POLLUTION_CHANGE_OVERLAY))
        .contains(
            new MiniMapLegend(
                "legend.falling",
                "legend.rising",
                List.of(0xff1746b8, 0xff8ab8ff, 0xffffc27a, 0xffd9660a),
                MiniMapHatching.SECOND_HALF));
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
        .isEqualTo(List.of(0xfffff2a8, 0xffff9e1f, 0xffd7261e, 0xff67000d));
  }

  @Test
  void showsTheColorsOfGrowthFromFallingToRising() {
    assertThat(MiniMapLegend.forMap(MapState.GROWTHRATE_OVERLAY))
        .get()
        .extracting(MiniMapLegend::colors)
        .isEqualTo(List.of(0xff67000d, 0xffd7641e, 0xff5fc25f, 0xffd9ffd0));
  }
}
