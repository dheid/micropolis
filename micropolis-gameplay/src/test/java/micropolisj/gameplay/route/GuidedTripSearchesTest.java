package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GuidedTripSearchesTest {

  @Test
  void sendsTheTripsOfATownAlongTheSameRoutes() {
    assertThat(BusyTown.guided().drive()).isEqualTo(BusyTown.plain().drive());
  }

  @Test
  void expandsFewerCellsThanThePlainSearches() {
    BusyTown guided = BusyTown.guided();
    BusyTown plain = BusyTown.plain();
    guided.drive();
    plain.drive();

    assertThat(guided.getExpandedCells()).isLessThan(plain.getExpandedCells());
  }
}
