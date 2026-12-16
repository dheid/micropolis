package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.sprite.AirplaneSprite;
import org.junit.jupiter.api.Test;

class AirCrashTest {

  @Test
  void crashingAFlyingAirplaneBringsItDown() {
    CityParts parts = TownFixture.flatParts(4);
    City city = new City(parts);
    AirplaneSprite plane = new AirplaneSprite(parts, 10, 10);
    parts.getSprites().add(plane);

    city.getDisasters().airCrash();

    assertThat(plane.isVisible()).isFalse();
  }

  @Test
  void crashReportsThatAnAirplaneWasFound() {
    CityParts parts = TownFixture.flatParts(4);
    City city = new City(parts);
    parts.getSprites().add(new AirplaneSprite(parts, 10, 10));

    assertThat(city.getDisasters().airCrash()).isTrue();
  }

  @Test
  void crashWithoutAirplaneReportsFailure() {
    City city = new City(TownFixture.flatParts(4));

    assertThat(city.getDisasters().airCrash()).isFalse();
  }
}
