package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

/** The map of how the land value changed since the year turned. */
class MiniMapSectionsTest {
  private static final int YEAR = 48;
  private static final int BLUE = 0xff1746b8;
  private static final int ORANGE = 0xffd9660a;

  private final YearStartCity city = new YearStartCity();
  private final YearStartOverlays yearStart = new YearStartOverlays();

  private List<MiniMapShade> shadesAfterAChangeOf(int change) {
    city.follow(yearStart);
    city.getLandValue().set(10, 10, 100);
    city.evaluateAt(YEAR);
    city.getLandValue().set(10, 10, 100 + change);
    return new MiniMapSections(yearStart).shades(city.source(), MapState.LANDVALUE_CHANGE_OVERLAY);
  }

  @Test
  void aRiseIsBlue() {
    assertThat(shadesAfterAChangeOf(40)).containsExactly(new MiniMapShade(10, 10, 2, BLUE));
  }

  @Test
  void aFallIsOrangeAndHatched() {
    assertThat(shadesAfterAChangeOf(-40))
        .containsExactly(new MiniMapShade(10, 10, 2, ORANGE, /* hatched= */ true));
  }

  @Test
  void aSmallerRiseIsPaler() {
    assertThat(shadesAfterAChangeOf(6)).extracting(MiniMapShade::argb).containsExactly(0xff8ab8ff);
  }

  @Test
  void aSmallChangeIsNotShaded() {
    assertThat(shadesAfterAChangeOf(3)).isEmpty();
  }

  @Test
  void aFallOfFiveIsNotShaded() {
    assertThat(shadesAfterAChangeOf(-5)).isEmpty();
  }

  @Test
  void nothingIsShadedBeforeTheFirstYearTurns() {
    city.follow(yearStart);
    city.getLandValue().set(10, 10, 100);

    assertThat(
            new MiniMapSections(yearStart).shades(city.source(), MapState.LANDVALUE_CHANGE_OVERLAY))
        .isEmpty();
  }
}
