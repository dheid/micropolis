package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CloudDriftTest {
  private static final int MINUTE = 60_000;

  @Test
  void theFieldHasMovedSixTilesAfterOneMinute() {
    assertThat(CloudDrift.offsetTiles(MINUTE)).isEqualTo(6f);
  }

  @Test
  void theFieldStandsStillAtTheStart() {
    assertThat(CloudDrift.offsetTiles(0)).isZero();
  }
}
