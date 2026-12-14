package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ZoneTypeTest {

  @ParameterizedTest
  @EnumSource(ZoneType.class)
  void trafficNeverArrivesOnBareGround(ZoneType zone) {
    assertThat(zone.isDestination(TileConstants.DIRT)).isFalse();
  }

  @ParameterizedTest
  @EnumSource(
      value = ZoneType.class,
      names = {"COMMERCIAL", "INDUSTRIAL"})
  void jobsAndShoppingTripsCanEndAtAHouse(ZoneType zone) {
    assertThat(zone.isDestination(TileConstants.LHTHR)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(
      value = ZoneType.class,
      names = {"RESIDENTIAL", "INDUSTRIAL"})
  void residentsAndWorkersCanArriveAtACommercialZone(ZoneType zone) {
    assertThat(zone.isDestination(TileConstants.COMBASE)).isTrue();
  }
}
