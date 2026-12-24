package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class YearStartOverlaysReleaseTest {
  private final YearStartOverlays overlays = new YearStartOverlays();

  @Test
  void letsGoOfTheDiscardedCity() {
    ReleaseProbe probe = followCityThenAnother();

    assertThat(probe.isReleased()).isTrue();
  }

  private ReleaseProbe followCityThenAnother() {
    YearStartCity discarded = new YearStartCity();
    discarded.follow(overlays);
    new YearStartCity().follow(overlays);
    return new ReleaseProbe(discarded);
  }
}
