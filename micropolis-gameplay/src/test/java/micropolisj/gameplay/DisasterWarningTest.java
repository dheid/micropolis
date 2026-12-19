package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.disaster.RandomDisasters;
import micropolisj.gameplay.sprite.AirplaneSprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The listeners hear of a disaster before it changes the city, so that a checkpoint can be kept.
 */
class DisasterWarningTest {
  private static final int STRIKES = 30_000;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final DisasterWarningListener listener =
      new DisasterWarningListener(() -> TownFixture.countTiles(city, FIRE, FIRE + 7));

  @BeforeEach
  void plantWoodsEverywhere() {
    parts.getCityEvents().subscribe(listener);
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      for (int x = 0; x < parts.getMap().getWidth(); x++) {
        parts.getMap().setTile(x, y, TileConstants.WOODS);
      }
    }
  }

  @Test
  void aFireIsAnnouncedBeforeItIgnitesATile() {
    city.getDisasters().fire();

    assertThat(listener.getProbedAtWarning()).containsExactly(0);
  }

  @Test
  void anEarthquakeIsAnnouncedOnce() {
    city.getDisasters().earthquake();

    assertThat(listener.getProbedAtWarning()).hasSize(1);
  }

  @Test
  void aFloodIsAnnouncedOnce() {
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, 10, TileConstants.RIVEDGE);
    }

    city.getDisasters().flood();

    assertThat(listener.getProbedAtWarning()).hasSize(1);
  }

  @Test
  void aMonsterIsAnnouncedOnce() {
    city.getDisasters().monster();

    assertThat(listener.getProbedAtWarning()).hasSize(1);
  }

  @Test
  void aTornadoIsAnnouncedOnce() {
    city.getDisasters().tornado();

    assertThat(listener.getProbedAtWarning()).hasSize(1);
  }

  @Test
  void aMeltdownIsAnnouncedBeforeItBurnsTheGround() {
    city.getDisasters().meltdownAt(30, 30);

    assertThat(listener.getProbedAtWarning()).containsExactly(0);
  }

  @Test
  void aCrashIsAnnouncedWhenAnAirplaneFlies() {
    parts.getSprites().add(new AirplaneSprite(parts, 10, 10));

    city.getDisasters().airCrash();

    assertThat(listener.getProbedAtWarning()).hasSize(1);
  }

  @Test
  void aCrashWithoutAirplaneIsNoDisaster() {
    city.getDisasters().airCrash();

    assertThat(listener.getProbedAtWarning()).isEmpty();
  }

  @Test
  void aDisasterByChanceIsAnnouncedToo() {
    RandomDisasters chance = new RandomDisasters(parts);
    for (int strike = 0; strike < STRIKES; strike++) {
      chance.strike();
    }

    assertThat(listener.getProbedAtWarning()).isNotEmpty();
  }
}
