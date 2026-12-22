package micropolisj.gameplay.power;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Changes of the counts that are no outage. */
class PowerLossSilenceTest {

  private final CountedZones city = new CountedZones();

  @Test
  void isSilentAboutTwoLostZones() {
    city.weeksWithDark(0, 2, 2, 2);

    assertThat(city.places()).isEmpty();
  }

  @Test
  void isSilentAboutNewZonesWithoutPower() {
    city.weeksWithDark(0);
    city.week(CountedZones.ZONES, 5);

    assertThat(city.places()).isEmpty();
  }

  @Test
  void isSilentAboutZonesThatWereBulldozed() {
    city.weeksWithDark(3);
    city.week(CountedZones.ZONES - 8, 3);

    assertThat(city.places()).isEmpty();
  }
}
