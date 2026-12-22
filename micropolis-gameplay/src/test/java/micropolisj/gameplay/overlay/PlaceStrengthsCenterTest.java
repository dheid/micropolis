package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.view.ZoneStrength;
import org.junit.jupiter.api.Test;

/** A zone close to the center of the city has this as a strength. */
class PlaceStrengthsCenterTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityCenterTrust trust = new CityCenterTrust();

  /** The strengths of the place with the center of the city so far away. */
  private List<ZoneStrength> strengthsOf(int columns, int rows) {
    return new PlaceStrengths(
            parts.getMap(), new FixedCenter(X + columns, Y + rows), trust, parts.getSettings())
        .strengthsAt(X, Y);
  }

  private List<ZoneStrength> strengthsWithACenter(int columns, int rows) {
    trust.setKnown(true);
    return strengthsOf(columns, rows);
  }

  @Test
  void twentyTilesFromTheCenterAreClose() {
    assertThat(strengthsWithACenter(12, 8)).containsExactly(ZoneStrength.CENTER_NEARBY);
  }

  @Test
  void twentyOneTilesFromTheCenterAreNot() {
    assertThat(strengthsWithACenter(12, 9)).isEmpty();
  }

  @Test
  void aCenterThatNoZoneGaveIsNone() {
    assertThat(strengthsOf(0, 0)).isEmpty();
  }
}
