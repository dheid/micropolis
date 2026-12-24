package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class WeakPointMapTest {

  @Test
  void explainsTheCrossOfTheModernPowerMap() {
    assertThat(WeakPointMap.forMap(MapState.POWER_OVERLAY, GameMode.MODERN))
        .map(WeakPointMap::legendKey)
        .contains("legend.weak_power");
  }

  @Test
  void marksNothingOnTheClassicPowerMap() {
    assertThat(WeakPointMap.forMap(MapState.POWER_OVERLAY, GameMode.CLASSIC)).isEmpty();
  }
}
