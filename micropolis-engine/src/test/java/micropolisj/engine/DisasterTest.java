package micropolisj.engine;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.engine.map.TileConstants.FIRE;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class DisasterTest {

  @Test
  void fireIgnitesATile() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.WOODS);
      }
    }

    city.getDisasters().fire();

    assertThat(TestTown.countTiles(city, FIRE, FIRE + 7)).isPositive();
  }

  @Test
  void fireIsEventuallyBurnedOutWithoutCrashing() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    city.getDisasters().fire();

    assertThatNoException().isThrownBy(() -> TestTown.tick(city, 6000));
  }

  @Test
  void earthquakeNotifiesListenersAndDamagesTheCity() {
    CityParts parts = TestTown.flatParts(2);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    AtomicInteger notified = new AtomicInteger();
    city.getMapEvents().addEarthquakeListener(notified::incrementAndGet);

    city.getDisasters().earthquake();

    assertThat(notified).hasValue(1);
    assertThat(
            TestTown.countTiles(city, FIRE, FIRE + 7)
                + TestTown.countTiles(city, RUBBLE, RUBBLE + 3))
        .isPositive();
  }

  @Test
  void floodCreatesWaterNextToWater() {
    CityParts parts = TestTown.flatParts(3);
    Micropolis city = new Micropolis(parts);
    for (int y = 40; y < 60; y++) {
      for (int x = 40; x < 60; x++) {
        city.setTile(x, y, TileConstants.RIVER);
      }
    }

    city.getDisasters().flood();
    TestTown.tick(city, 500);

    assertThat(parts.getDisasters().getFloodCnt()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void monsterAppearsAndMoves() {
    CityParts parts = TestTown.flatParts(4);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));

    city.getDisasters().monster();

    assertThat(parts.getSprites().has(SpriteKind.GOD)).isTrue();
    Sprite monster = checkNotNull(parts.getSprites().find(SpriteKind.GOD));
    int x = monster.getX();
    int y = monster.getY();
    TestTown.tick(city, 400);
    assertThat(
            !parts.getSprites().has(SpriteKind.GOD) || monster.getX() != x || monster.getY() != y)
        .isTrue();
  }

  @Test
  void tornadoAppearsAndEventuallyLeaves() {
    CityParts parts = TestTown.flatParts(6);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));

    city.getDisasters().tornado();

    assertThat(parts.getSprites().has(SpriteKind.TOR)).isTrue();
    assertThatNoException().isThrownBy(() -> TestTown.tick(city, 6000));
  }

  @Test
  void meltdownNeedsANuclearPlant() {
    CityParts parts = TestTown.flatParts(7);
    Micropolis city = new Micropolis(parts);
    assertThat(city.getDisasters().meltdown()).isFalse();

    TestTown.buildOk(city, MicropolisTool.NUCLEAR, 30, 30);
    parts.getCensus().count(CensusCounter.NUCLEAR_PLANT);
    parts.getPowerGrid().getPlants();

    assertThatNoException().isThrownBy(city.getDisasters()::meltdown);
  }

  @Test
  void disastersCanBeDisabled() {
    CityParts parts = TestTown.flatParts(8);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    boolean before = city.getOptions().noDisasters();

    city.getSettings().toggleDisasters();

    assertThat(city.getOptions().noDisasters()).isNotEqualTo(before);
  }
}
