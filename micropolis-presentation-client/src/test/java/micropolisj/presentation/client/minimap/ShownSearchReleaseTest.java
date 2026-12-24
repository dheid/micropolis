package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class ShownSearchReleaseTest {
  private final MiniMapSearches searches = new MiniMapSearches();

  @Test
  void letsGoOfTheDiscardedCity() {
    ReleaseProbe probe = showCityThenAnother();

    assertThat(probe.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenAnother() {
    DistrictCity discarded = new DistrictCity();
    searches.follow(discarded.source(), MapState.DISTRICT_OVERLAY, GameMode.MODERN);
    searches.follow(new DistrictCity().source(), MapState.DISTRICT_OVERLAY, GameMode.MODERN);
    return new ReleaseProbe(discarded);
  }
}
