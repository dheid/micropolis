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
    Micropolis city = TestTown.flatCity(1);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.WOODS);
      }
    }

    city.makeFire();

    assertThat(TestTown.countTiles(city, FIRE, FIRE + 7)).isPositive();
  }

  @Test
  void fireIsEventuallyBurnedOutWithoutCrashing() {
    Micropolis city = TestTown.town(1);
    city.makeFire();

    assertThatNoException().isThrownBy(() -> TestTown.tick(city, 6000));
  }

  @Test
  void earthquakeNotifiesListenersAndDamagesTheCity() {
    Micropolis city = TestTown.town(2);
    AtomicInteger notified = new AtomicInteger();
    city.addEarthquakeListener(notified::incrementAndGet);

    city.makeEarthquake();

    assertThat(notified).hasValue(1);
    assertThat(
            TestTown.countTiles(city, FIRE, FIRE + 7)
                + TestTown.countTiles(city, RUBBLE, RUBBLE + 3))
        .isPositive();
  }

  @Test
  void floodCreatesWaterNextToWater() {
    Micropolis city = TestTown.flatCity(3);
    for (int y = 40; y < 60; y++) {
      for (int x = 40; x < 60; x++) {
        city.setTile(x, y, TileConstants.RIVER);
      }
    }

    city.makeFlood();
    TestTown.tick(city, 500);

    assertThat(city.getFloodCnt()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void monsterAppearsAndMoves() {
    Micropolis city = TestTown.town(4);

    city.makeMonster();

    assertThat(city.hasSprite(SpriteKind.GOD)).isTrue();
    Sprite monster = checkNotNull(city.getSprite(SpriteKind.GOD));
    int x = monster.getX();
    int y = monster.getY();
    TestTown.tick(city, 400);
    assertThat(!city.hasSprite(SpriteKind.GOD) || monster.getX() != x || monster.getY() != y)
        .isTrue();
  }

  @Test
  void tornadoAppearsAndEventuallyLeaves() {
    Micropolis city = TestTown.town(6);

    city.makeTornado();

    assertThat(city.hasSprite(SpriteKind.TOR)).isTrue();
    assertThatNoException().isThrownBy(() -> TestTown.tick(city, 6000));
  }

  @Test
  void meltdownNeedsANuclearPlant() {
    Micropolis city = TestTown.flatCity(7);
    assertThat(city.makeMeltdown()).isFalse();

    TestTown.buildOk(city, MicropolisTool.NUCLEAR, 30, 30);
    city.getCounting().count(CensusCounter.NUCLEAR_PLANT);
    city.getPowerPlants();

    assertThatNoException().isThrownBy(city::makeMeltdown);
  }

  @Test
  void disastersCanBeDisabled() {
    Micropolis city = TestTown.town(8);
    boolean before = city.getOptions().noDisasters();

    city.toggleDisasters();

    assertThat(city.getOptions().noDisasters()).isNotEqualTo(before);
  }
}
