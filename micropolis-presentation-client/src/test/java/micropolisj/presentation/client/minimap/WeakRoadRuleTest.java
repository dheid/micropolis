package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** The marks of the traffic map follow the rule of the city that is shown now, not of the last. */
class WeakRoadRuleTest {
  private final MiniMapSearches searches = new MiniMapSearches();

  /** The front end shows the tiles of a city first and tells its rule after that. */
  private void show(MapSource city, AtomicBoolean railsCountAsRoads) {
    searches.follow(city, MapState.TRAFFIC_OVERLAY, GameMode.MODERN);
    searches.setRailsCountAsRoads(railsCountAsRoads::get);
  }

  private static MapSource withRail() {
    MapSource any = new City(new Random(1)).getMapSource();
    return new MapSource(
        RoadTiles.withRail(), any.overlays(), any.sprites(), any.events(), any.wind());
  }

  @Test
  void marksByTheRuleOfTheCityShownNow() {
    show(withRail(), new AtomicBoolean(true));

    show(withRail(), new AtomicBoolean(false));

    assertThat(searches.getWeakPoints().getFound()).isEqualTo(List.of(RoadTiles.MIDDLE));
  }

  @Test
  void letsGoOfTheRuleOfTheDiscardedCity() {
    ReleaseProbe discarded = showCityThenAnother();

    assertThat(discarded.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenAnother() {
    AtomicBoolean rule = new AtomicBoolean(true);
    show(withRail(), rule);
    // a map chosen again takes the rule that is known then
    searches.follow(withRail(), MapState.TRAFFIC_OVERLAY, GameMode.MODERN);
    show(withRail(), new AtomicBoolean(false));
    return new ReleaseProbe(rule);
  }
}
