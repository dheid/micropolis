package micropolisj.engine.sprite;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import micropolisj.engine.SpriteKind;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SpriteControlTest {

  private static List<SpriteKind> kinds(CityParts parts) {
    List<SpriteKind> kinds = new ArrayList<>();
    parts.getSprites().view().forEach(sprite -> kinds.add(sprite.getKind()));
    return kinds;
  }

  private static MonsterSprite monsterOf(CityParts parts) {
    return (MonsterSprite) checkNotNull(parts.getSprites().find(SpriteKind.GOD));
  }

  @Test
  void aSecondCallReusesTheMonster() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    city.getDisasters().monster();
    city.getDisasters().monster();

    assertThat(kinds(parts)).containsExactly(SpriteKind.GOD);
  }

  @Test
  void theMonsterStartsInARiverIfThereIsOne() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.RIVER);
      }
    }
    city.getDisasters().monster();

    assertThat(kinds(parts)).containsExactly(SpriteKind.GOD);
  }

  @Test
  void aSecondCallSendsTheMonsterBackToThePollution() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    city.getDisasters().monster();
    MonsterSprite monster = monsterOf(parts);
    int destX = monster.getDestX();
    int destY = monster.getDestY();

    city.getDisasters().monster();

    assertThat(monster)
        .extracting(MonsterSprite::getDestX, MonsterSprite::getDestY)
        .containsExactly(destX, destY);
  }

  @Test
  void aSecondCallReusesTheTornado() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    city.getDisasters().tornado();
    city.getDisasters().tornado();

    assertThat(kinds(parts)).containsExactly(SpriteKind.TOR);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8})
  void shipsEnterThroughAChannelAtTheMapEdge(long seed) {
    CityParts parts = TestTown.flatParts(seed);
    Micropolis city = new Micropolis(parts);
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.CHANNEL);
      }
    }
    parts.getSpawner().generateShip();

    assertThat(kinds(parts)).containsExactly(SpriteKind.SHI);
  }

  @ParameterizedTest
  @CsvSource({"10, 11", "110, 7"})
  void planesTakeOffTowardsTheRoomierSide(int xpos, int frame) {
    assertThat(new AirplaneSprite(TestTown.flatParts(1), xpos, 50).getFrame()).isEqualTo(frame);
  }

  @Test
  void collidingPlanesExplode() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    parts.getSpawner().generatePlane(50, 50);
    parts.getSpawner().generateCopter(50, 50);
    TestTown.tick(city, 3);

    assertThat(kinds(parts)).doesNotContain(SpriteKind.AIR, SpriteKind.COP);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void theCopterHeadsForDisasters(boolean monster) {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = new Micropolis(parts);
    if (monster) {
      city.getDisasters().monster();
    } else {
      city.getDisasters().tornado();
    }
    HelicopterSprite copter = new HelicopterSprite(parts, 1, 1);
    int startX = copter.getX();
    for (int i = 0; i < 1600; i++) {
      copter.moveImpl();
    }

    assertThat(copter.getX()).isNotEqualTo(startX);
  }
}
