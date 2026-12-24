package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.MapState.TRAFFIC_OVERLAY;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The roads whose loss cuts zones off, marked on the modern traffic map. */
class WeakRoadMapTest {

  private static List<CityLocation> marks(TileView tiles, boolean railsCountAsRoads) {
    return WeakPointMap.forMap(TRAFFIC_OVERLAY, GameMode.MODERN, () -> railsCountAsRoads)
        .map(WeakPointMap::marks)
        .map(marks -> marks.apply(tiles))
        .orElse(List.of());
  }

  @Test
  void explainsTheCrossOfTheModernTrafficMap() {
    assertThat(WeakPointMap.forMap(TRAFFIC_OVERLAY, GameMode.MODERN, () -> false))
        .map(WeakPointMap::legendKey)
        .contains("legend.weak_road");
  }

  @Test
  void marksNothingOnTheClassicTrafficMap() {
    assertThat(WeakPointMap.forMap(TRAFFIC_OVERLAY, GameMode.CLASSIC, () -> false)).isEmpty();
  }

  @Test
  void marksTheMiddleOfTheRoadWhoseLossCutsZonesOff() {
    assertThat(marks(RoadTiles.island(), /* railsCountAsRoads= */ false))
        .containsExactly(RoadTiles.MIDDLE);
  }

  @Test
  void marksNoRoadWhileARailKeepsTheIslandConnected() {
    assertThat(marks(RoadTiles.withRail(), /* railsCountAsRoads= */ true)).isEmpty();
  }

  @Test
  void marksTheRoadWhileTheRailDoesNotCount() {
    assertThat(marks(RoadTiles.withRail(), /* railsCountAsRoads= */ false))
        .containsExactly(RoadTiles.MIDDLE);
  }
}
