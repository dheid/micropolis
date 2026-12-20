package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What the query tool calls a tile in the modern mode. */
class QueryNamesModernTest {
  private static final int X = 30;
  private static final int Y = 30;
  private static final int FIRST_COAL_SMOKE = 916;
  private static final int LAST_COAL_SMOKE = 931;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private List<Integer> namesOf(int first, int last) {
    city.getSettings().setMode(GameMode.MODERN);
    return IntStream.rangeClosed(first, last).map(this::nameOf).boxed().toList();
  }

  private int nameOf(int tile) {
    parts.getMap().setTile(X, Y, (char) tile);
    return city.getZoneQuery().statusAt(X, Y).getBuilding();
  }

  @Test
  void namesTheHospital() {
    assertThat(namesOf(TileConstants.HOSPITAL - 4, TileConstants.HOSPITAL + 4)).containsOnly(28);
  }

  @Test
  void namesTheChurch() {
    assertThat(namesOf(TileConstants.CHURCH - 4, TileConstants.CHURCH + 4)).containsOnly(29);
  }

  @Test
  void namesAPark() {
    assertThat(namesOf(TileConstants.WOODS2, TileConstants.WOODS2 + 3)).containsOnly(30);
  }

  @Test
  void namesTheSmokeOfTheCoalPowerPlant() {
    assertThat(namesOf(FIRST_COAL_SMOKE, LAST_COAL_SMOKE)).containsOnly(31);
  }

  @Test
  void keepsTheNameOfAHouse() {
    assertThat(namesOf(TileConstants.RESCLR, TileConstants.RESCLR)).containsOnly(10);
  }

  @Test
  void keepsTheNameOfANaturalTree() {
    assertThat(namesOf(TileConstants.WOODS, TileConstants.WOODS)).containsOnly(2);
  }
}
