package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class ShownDistrictsReleaseTest {
  private final ShownDistricts districts = new ShownDistricts();

  @Test
  void letsGoOfTheDiscardedCity() {
    ReleaseProbe probe = showCityThenAnother();

    assertThat(probe.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenAnother() {
    DistrictCity discarded = new DistrictCity();
    districts.show(discarded.source(), MapState.DISTRICT_OVERLAY);
    districts.show(new DistrictCity().source(), MapState.DISTRICT_OVERLAY);
    return new ReleaseProbe(discarded);
  }
}
