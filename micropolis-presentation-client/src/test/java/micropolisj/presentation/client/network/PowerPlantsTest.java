package micropolisj.presentation.client.network;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The plants as the source of the power network. */
class PowerPlantsTest {
  private static final int ROW = 5;

  @Test
  void reportsNothingBetweenTwoPlants() {
    PowerMap map =
        new PowerMap(40, 20)
            .plant(2, ROW)
            .wire(5, ROW, 7, ROW)
            .zones(4, 9, ROW)
            .wire(20, ROW, 22, ROW)
            .plant(24, ROW);

    assertThat(NetworkWeakPoints.ofPower().find(map)).isEmpty();
  }

  @Test
  void ignoresZonesWithoutAnyPlant() {
    PowerMap map = new PowerMap(40, 20).plant(2, ROW).wire(7, ROW, 9, ROW).zones(4, 11, ROW);

    assertThat(NetworkWeakPoints.ofPower().find(map)).isEmpty();
  }
}
