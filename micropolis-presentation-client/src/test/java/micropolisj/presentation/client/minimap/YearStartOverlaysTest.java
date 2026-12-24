package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

class YearStartOverlaysTest {
  private static final int YEAR = 48;

  private final YearStartCity city = new YearStartCity();
  private final YearStartOverlays overlays = new YearStartOverlays();

  @Test
  void isUnknownBeforeTheFirstYearTurns() {
    city.follow(overlays);
    city.evaluateAt(1);

    assertThat(overlays.isKnown()).isFalse();
  }

  @Test
  void tellsHowMuchTheLandValueRoseSinceTheYearTurned() {
    city.follow(overlays);
    city.getLandValue().set(10, 10, 100);
    city.evaluateAt(YEAR);

    city.getLandValue().set(10, 10, 120);

    assertThat(overlays.change(MapState.LANDVALUE_OVERLAY, 10, 10)).isEqualTo(20);
  }

  @Test
  void tellsHowMuchTheCrimeFell() {
    city.follow(overlays);
    city.getCrime().set(3, 7, 90);
    city.evaluateAt(YEAR);

    city.getCrime().set(3, 7, 40);

    assertThat(overlays.change(MapState.CRIME_OVERLAY, 3, 7)).isEqualTo(-50);
  }

  @Test
  void tellsHowMuchThePollutionRose() {
    city.follow(overlays);
    city.evaluateAt(YEAR);

    city.getPollution().set(119, 99, 7);

    assertThat(overlays.change(MapState.POLLUTE_OVERLAY, 119, 99)).isEqualTo(7);
  }

  @Test
  void keepsTheCopyWhenTheCityEvaluatesAgainInTheSameYear() {
    city.follow(overlays);
    city.evaluateAt(YEAR);
    city.getLandValue().set(10, 10, 20);

    city.evaluateAt(YEAR + 1);

    assertThat(overlays.change(MapState.LANDVALUE_OVERLAY, 10, 10)).isEqualTo(20);
  }

  @Test
  void isUnknownAgainAfterTheMapWasReplaced() {
    city.follow(overlays);
    city.evaluateAt(YEAR);

    city.replaceMapAt(5 * YEAR);
    city.evaluateAt(5 * YEAR);

    assertThat(overlays.isKnown()).isFalse();
  }

  @Test
  void isUnknownAgainForAnotherCity() {
    city.follow(overlays);
    city.evaluateAt(YEAR);

    new YearStartCity().follow(overlays);

    assertThat(overlays.isKnown()).isFalse();
  }

  @Test
  void remembersNoOtherMap() {
    city.follow(overlays);
    city.evaluateAt(YEAR);

    assertThatThrownBy(() -> overlays.change(MapState.POPDEN_OVERLAY, 0, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
