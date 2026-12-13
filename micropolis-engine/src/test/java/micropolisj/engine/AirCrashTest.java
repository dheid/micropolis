package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.sprite.AirplaneSprite;
import org.junit.jupiter.api.Test;

class AirCrashTest {

  @Test
  void crashingAFlyingAirplaneBringsItDown() {
    CityParts parts = TestTown.flatParts(4);
    Micropolis city = new Micropolis(parts);
    AirplaneSprite plane = new AirplaneSprite(parts, 10, 10);
    parts.getSprites().add(plane);

    city.getDisasters().airCrash();

    assertThat(plane.isVisible()).isFalse();
  }

  @Test
  void crashReportsThatAnAirplaneWasFound() {
    CityParts parts = TestTown.flatParts(4);
    Micropolis city = new Micropolis(parts);
    parts.getSprites().add(new AirplaneSprite(parts, 10, 10));

    assertThat(city.getDisasters().airCrash()).isTrue();
  }

  @Test
  void crashWithoutAirplaneReportsFailure() {
    Micropolis city = new Micropolis(TestTown.flatParts(4));

    assertThat(city.getDisasters().airCrash()).isFalse();
  }
}
