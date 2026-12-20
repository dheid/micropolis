package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

class MiniMapShadesTest {
  @Test
  void mapsWithoutSectionOverlaysHaveNoShades() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(250), MapState.TRAFFIC_OVERLAY)).isEmpty();
  }

  @Test
  void valuesBelowTheFirstLevelAreNotShaded() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(49), MapState.CRIME_OVERLAY)).isEmpty();
  }

  @Test
  void weakPollutionIsMadeVisible() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(40), MapState.POLLUTE_OVERLAY))
        .extracting(MiniMapShade::argb)
        .containsOnly(0xfffff2a8);
  }

  @Test
  void strongGrowthIsPaleGreen() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(101), MapState.GROWTHRATE_OVERLAY))
        .extracting(MiniMapShade::argb)
        .containsOnly(0xffd9ffd0);
  }

  @Test
  void weakGrowthIsNotShown() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(20), MapState.GROWTHRATE_OVERLAY)).isEmpty();
  }

  @Test
  void strongDeclineIsDarkRed() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(-101), MapState.GROWTHRATE_OVERLAY))
        .extracting(MiniMapShade::argb)
        .containsOnly(0xff67000d);
  }

  @Test
  void theHighestLevelIsDarkRed() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(200), MapState.POPDEN_OVERLAY))
        .extracting(MiniMapShade::argb)
        .containsOnly(0xff67000d);
  }

  @Test
  void sectionsOfAnOverlayAreShadedOverTheTiles() {
    assertThat(MiniMapScene.shades(FixedMap.shadedBy(160), MapState.CRIME_OVERLAY))
        .contains(new MiniMapShade(2, 2, 2, 0xffd7261e))
        .hasSize(6);
  }
}
