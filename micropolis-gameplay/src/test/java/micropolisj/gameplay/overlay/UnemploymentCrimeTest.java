package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** The crime of a place by the unemployment rating. */
class UnemploymentCrimeTest {

  private static final int X = 32;
  private static final int Y = 32;
  private static final int FULL_UNEMPLOYMENT = 255;

  private final CityParts parts = TownFixture.flatParts(1);
  private final OverlayScans scans = parts.getScans();

  UnemploymentCrimeTest() {
    parts.getMap().setTile(X, Y, HOUSE);
    scans.scanLand(0);
    scans.scanLand(0);
  }

  private int crimeWithUnemployment(int rating) {
    scans.scanCrime(rating);
    return scans.getViews().crime().valueAt(X, Y);
  }

  @Test
  void unemploymentRaisesTheCrime() {
    int without = crimeWithUnemployment(0);

    assertThat(crimeWithUnemployment(FULL_UNEMPLOYMENT)).isGreaterThan(without);
  }

  @Test
  void aSurplusOfJobsChangesNothing() {
    int without = crimeWithUnemployment(0);

    assertThat(crimeWithUnemployment(-FULL_UNEMPLOYMENT)).isEqualTo(without);
  }
}
