package micropolisj.gameplay.power;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** Which weeks of counts make {@link PowerLossNotice} report. */
class PowerLossNoticeTest {

  private final CountedZones city = new CountedZones();

  @Test
  void reportsThreeLostZonesOnce() {
    city.weeksWithDark(0, 3, 3, 3, 3);

    assertThat(city.places()).hasSize(1);
  }

  @Test
  void countsZonesThatOneMapScanSplitsOverTwoWeeks() {
    city.weeksWithDark(0, 2, 4, 4);

    assertThat(city.places()).hasSize(1);
  }

  @Test
  void reportsAnOutageOnceThatOneMapScanSplitsIntoTwoLargeParts() {
    city.weeksWithDark(0, 3, 6, 6, 6);

    assertThat(city.places()).hasSize(1);
  }

  @Test
  void reportsAgainWhenThePowerCameBackAndGoesAgain() {
    city.weeksWithDark(0, 4, 4, 0, 0, 4);

    assertThat(city.places()).hasSize(2);
  }

  @Test
  void reportsAgainWhenThreeMoreZonesAreDark() {
    city.weeksWithDark(0, 4, 4, 4, 7);

    assertThat(city.places()).hasSize(2);
  }

  @Test
  void staysSilentWhileAShortageMovesAmongTheZones() {
    city.weeksWithDark(0, 5, 8, 4, 7, 3, 6, 4, 7);

    assertThat(city.places()).hasSize(1);
  }

  @Test
  void showsTheDarkZoneNearestToTheMiddleOfThem() {
    city.addDarkZone(10);
    city.addDarkZone(70);

    city.weeksWithDark(0, 3);

    assertThat(city.places()).containsExactly(new CityLocation(30, CountedZones.ROW));
  }
}
