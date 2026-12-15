package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

class CrimeScanTest {

  private final CrimeScan scan = new CrimeScan(8, 8, new Random(1));
  private final OverlayGrid landValue = new OverlayGrid(8, 8, OverlayGrid.HALF);
  private final OverlayGrid density = new OverlayGrid(8, 8, OverlayGrid.HALF);
  private final OverlayGrid police = new OverlayGrid(8, 8, OverlayGrid.EIGHTH);

  @Test
  void ratesCrimeFromLandValueDensityAndPolice() {
    landValue.setCell(0, 0, 50);
    density.setCell(0, 0, 40);
    police.setCell(0, 0, 18);

    scan.scan(landValue, density, police);

    assertThat(scan.getCrime().cellAt(0, 0)).isEqualTo(100);
  }

  @Test
  void averagesThePlacesWithALandValue() {
    landValue.setCell(0, 0, 28);
    landValue.setCell(1, 0, 68);

    assertThat(scan.scan(landValue, density, police)).isEqualTo(80);
  }

  @Test
  void clearsTheCrimeOfAnAbandonedPlace() {
    landValue.setCell(0, 0, 28);
    scan.scan(landValue, density, police);
    landValue.setCell(0, 0, 0);

    scan.scan(landValue, density, police);

    assertThat(scan.getCrime().cellAt(0, 0)).isZero();
  }
}
