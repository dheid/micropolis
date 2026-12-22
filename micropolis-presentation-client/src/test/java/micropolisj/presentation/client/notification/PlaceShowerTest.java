package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.minimap.MiniMapModel;
import org.junit.jupiter.api.Test;

/** Showing a message centers the map on its place and picks the small map that explains it. */
class PlaceShowerTest {
  private final CenteringViewport viewport = new CenteringViewport();
  private final MiniMapModel miniMap =
      new MiniMapModel(new City(new Random(1)).getMapSource(), viewport);
  private final PlaceShower shower = new PlaceShower(miniMap);

  @Test
  void centersTheMapOnThePlace() {
    shower.show(MicropolisMessage.MONSTER_REPORT, new CityLocation(30, 24));

    assertThat(viewport.getCenter()).isEqualTo("30.0,24.0");
  }

  @Test
  void leavesTheMapWhereItIsWithoutAPlace() {
    String before = viewport.getCenter();

    shower.show(MicropolisMessage.HIGH_CRIME, null);

    assertThat(viewport.getCenter()).isEqualTo(before);
  }

  @Test
  void showsTheCrimeMapForCrime() {
    shower.show(MicropolisMessage.HIGH_CRIME, null);

    assertThat(miniMap.getState()).isEqualTo(MapState.CRIME_OVERLAY);
  }

  @Test
  void showsThePowerGridForZonesThatLostPower() {
    shower.show(MicropolisMessage.ZONES_LOST_POWER, new CityLocation(30, 24));

    assertThat(miniMap.getState()).isEqualTo(MapState.POWER_OVERLAY);
  }

  @Test
  void hasSomethingToShowForAProblemWithoutAPlace() {
    assertThat(PlaceShower.canShow(MicropolisMessage.HIGH_POLLUTION, null)).isTrue();
  }

  @Test
  void hasNothingToShowForAdviceWithoutAPlace() {
    assertThat(PlaceShower.canShow(MicropolisMessage.NEED_RES, null)).isFalse();
  }

  @Test
  void showsTheCrimeMapForRisingCrime() {
    shower.show(MicropolisMessage.CRIME_RISING, null);

    assertThat(miniMap.getState()).isEqualTo(MapState.CRIME_OVERLAY);
  }

  @Test
  void showsThePollutionMapForRisingPollution() {
    shower.show(MicropolisMessage.POLLUTION_RISING, null);

    assertThat(miniMap.getState()).isEqualTo(MapState.POLLUTE_OVERLAY);
  }
}
