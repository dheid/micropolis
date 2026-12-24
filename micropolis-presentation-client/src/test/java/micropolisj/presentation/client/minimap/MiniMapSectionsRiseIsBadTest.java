package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

/** For crime and pollution a rise is bad: rising is orange and hatched, falling is blue. */
class MiniMapSectionsRiseIsBadTest {
  private static final int YEAR = 48;
  private static final int BLUE = 0xff1746b8;
  private static final int ORANGE = 0xffd9660a;

  private final YearStartCity city = new YearStartCity();
  private final YearStartOverlays yearStart = new YearStartOverlays();

  private List<MiniMapShade> shadesOfCrimeAfterAChangeOf(int change) {
    city.follow(yearStart);
    city.getCrime().set(10, 10, 100);
    city.evaluateAt(YEAR);
    city.getCrime().set(10, 10, 100 + change);
    return new MiniMapSections(yearStart).shades(city.source(), MapState.CRIME_CHANGE_OVERLAY);
  }

  @Test
  void aRiseOfCrimeIsOrangeAndHatched() {
    assertThat(shadesOfCrimeAfterAChangeOf(40))
        .containsExactly(new MiniMapShade(10, 10, 2, ORANGE, /* hatched= */ true));
  }

  @Test
  void aFallOfCrimeIsBlue() {
    assertThat(shadesOfCrimeAfterAChangeOf(-40)).containsExactly(new MiniMapShade(10, 10, 2, BLUE));
  }

  @Test
  void aFallOfPollutionIsBlue() {
    city.follow(yearStart);
    city.getPollution().set(10, 10, 100);
    city.evaluateAt(YEAR);
    city.getPollution().set(10, 10, 60);

    assertThat(
            new MiniMapSections(yearStart).shades(city.source(), MapState.POLLUTION_CHANGE_OVERLAY))
        .containsExactly(new MiniMapShade(10, 10, 2, BLUE));
  }
}
