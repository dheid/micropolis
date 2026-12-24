package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TileGroupTest {
  @ParameterizedTest
  @CsvSource({
    "0, EMPTY_LAND",
    "2, WATER",
    "4, WATER",
    "5, SHORE",
    "20, SHORE",
    "21, WOODS",
    "39, WOODS",
    "40, PARK",
    "43, PARK",
    "44, EMPTY_LAND",
    "48, WATER",
    "52, EMPTY_LAND",
    "56, FIRE",
    "63, FIRE",
    "1160, WOODS",
    "840, PARK",
    "1090, PARK",
    "1080, PARK"
  })
  void tellsKindsOfNatureApart(int tile, TileGroup group) {
    assertThat(TileGroup.fromTile(tile)).isEqualTo(group);
  }

  @ParameterizedTest
  @CsvSource({
    "66, QUIET_ROAD",
    "80, LIGHT_TRAFFIC",
    "143, LIGHT_TRAFFIC",
    "144, DENSE_TRAFFIC",
    "206, DENSE_TRAFFIC",
    "226, OTHER_BUILDING",
    "237, QUIET_ROAD",
    "1184, LIGHT_TRAFFIC",
    "1248, DENSE_TRAFFIC"
  })
  void tellsTheTrafficOnRoadsApart(int tile, TileGroup group) {
    assertThat(TileGroup.fromTile(tile)).isEqualTo(group);
  }

  @ParameterizedTest
  @CsvSource({
    "244, OTHER_BUILDING",
    "249, HOMES",
    "260, HOMES",
    "265, HOMES",
    "283, DENSE_HOMES",
    "409, OTHER_BUILDING",
    "427, OTHER_BUILDING",
    "445, SMALL_SHOPS",
    "454, BUSY_SHOPS",
    "458, BUSY_SHOPS",
    "616, OTHER_BUILDING",
    "625, LIGHT_INDUSTRY",
    "643, HEAVY_INDUSTRY",
    "639, HEAVY_INDUSTRY",
    "698, PORT",
    "693, PORT",
    "750, POWER_PLANT",
    "816, POWER_PLANT",
    "784, OTHER_BUILDING",
    "800, STADIUM_GAME",
    "932, STADIUM_GAME",
    "947, STADIUM_GAME"
  })
  void tellsBuildingsApart(int tile, TileGroup group) {
    assertThat(TileGroup.fromTile(tile)).isEqualTo(group);
  }
}
