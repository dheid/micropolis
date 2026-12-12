package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SpriteControlTest {

  private static List<SpriteKind> kinds(Micropolis city) {
    List<SpriteKind> kinds = new ArrayList<>();
    city.getSprites().forEach(sprite -> kinds.add(sprite.getKind()));
    return kinds;
  }

  @Test
  void aSecondCallReusesTheMonster() {
    Micropolis city = TestTown.flatCity(1);
    city.makeMonster();
    city.makeMonster();

    assertThat(kinds(city)).containsExactly(SpriteKind.GOD);
  }

  @Test
  void theMonsterStartsInARiverIfThereIsOne() {
    Micropolis city = TestTown.flatCity(1);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.RIVER);
      }
    }
    city.makeMonster();

    assertThat(kinds(city)).containsExactly(SpriteKind.GOD);
  }

  @Test
  void aSecondCallReusesTheTornado() {
    Micropolis city = TestTown.flatCity(1);
    city.makeTornado();
    city.makeTornado();

    assertThat(kinds(city)).containsExactly(SpriteKind.TOR);
  }

  @ParameterizedTest
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8})
  void shipsEnterThroughAChannelAtTheMapEdge(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.CHANNEL);
      }
    }
    city.generateShip();

    assertThat(kinds(city)).containsExactly(SpriteKind.SHI);
  }

  @ParameterizedTest
  @CsvSource({"10, 11", "110, 7"})
  void planesTakeOffTowardsTheRoomierSide(int xpos, int frame) {
    assertThat(new AirplaneSprite(TestTown.flatCity(1), xpos, 50).getFrame()).isEqualTo(frame);
  }

  @Test
  void collidingPlanesExplode() {
    Micropolis city = TestTown.flatCity(1);
    city.generatePlane(50, 50);
    city.generateCopter(50, 50);
    TestTown.tick(city, 3);

    assertThat(kinds(city)).doesNotContain(SpriteKind.AIR, SpriteKind.COP);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void theCopterHeadsForDisasters(boolean monster) {
    Micropolis city = TestTown.flatCity(1);
    if (monster) {
      city.makeMonster();
    } else {
      city.makeTornado();
    }
    HelicopterSprite copter = new HelicopterSprite(city, 1, 1);
    int startX = copter.getX();
    for (int i = 0; i < 1600; i++) {
      copter.moveImpl();
    }

    assertThat(copter.getX()).isNotEqualTo(startX);
  }
}
