package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.HROADPOWER;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.LVRAIL;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.RAILVPOWERH;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.ROADS2;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.VRAILROAD;
import static micropolisj.foundation.map.TileConstants.VROADPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Characterization tests for the road, rail and wire tools. */
class RoadLikeToolTest {

  private static final int X = 30;
  private static final int Y = 30;

  private static int fundsSpentBuildingAt(City city, MicropolisTool tool) {
    int before = city.getBudget().getTotalFunds();
    tool.beginStroke(city.getToolTarget(), X, Y).apply();
    return before - city.getBudget().getTotalFunds();
  }

  private static Stream<Arguments> tileOverlays() {
    return Stream.of(
        Arguments.of(MicropolisTool.ROADS, LHPOWER, VROADPOWER),
        Arguments.of(MicropolisTool.ROADS, LVPOWER, HROADPOWER),
        Arguments.of(MicropolisTool.ROADS, LHRAIL, HRAILROAD),
        Arguments.of(MicropolisTool.ROADS, LVRAIL, VRAILROAD),
        Arguments.of(MicropolisTool.RAIL, LHPOWER, RAILVPOWERH),
        Arguments.of(MicropolisTool.RAIL, LVPOWER, RAILHPOWERV),
        Arguments.of(MicropolisTool.RAIL, ROADS, VRAILROAD),
        Arguments.of(MicropolisTool.RAIL, ROADS2, HRAILROAD),
        Arguments.of(MicropolisTool.WIRE, ROADS, HROADPOWER),
        Arguments.of(MicropolisTool.WIRE, ROADS2, VROADPOWER),
        Arguments.of(MicropolisTool.WIRE, LHRAIL, RAILHPOWERV),
        Arguments.of(MicropolisTool.WIRE, LVRAIL, RAILVPOWERH));
  }

  @ParameterizedTest(name = "{0} on tile {1} gives tile {2}")
  @MethodSource("tileOverlays")
  void toolCrossesExistingInfrastructure(MicropolisTool tool, char existing, char expected) {
    City city = TownFixture.flatCity(1);
    city.getCityMap().setTile(X, Y, existing);

    tool.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(expected);
  }

  @Test
  void roadOnDirtCostsTenFunds() {
    City city = TownFixture.flatCity(2);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(10);
  }

  @Test
  void railOnDirtCostsTwentyFunds() {
    City city = TownFixture.flatCity(3);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.RAIL)).isEqualTo(20);
  }

  @Test
  void wireOnDirtCostsFiveFunds() {
    City city = TownFixture.flatCity(4);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.WIRE)).isEqualTo(5);
  }

  @Test
  void autoBulldozeClearsRubbleAtOneExtraFund() {
    City city = TownFixture.flatCity(10);
    city.getCityMap().setTile(X, Y, RUBBLE);

    assertThat(fundsSpentBuildingAt(city, MicropolisTool.ROADS)).isEqualTo(11);
  }

  @Test
  void withoutAutoBulldozeRoadOnRubbleIsRejected() {
    City city = TownFixture.flatCity(11);
    city.getSettings().toggleAutoBulldoze();
    city.getCityMap().setTile(X, Y, RUBBLE);

    ToolResult result = MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(result).isEqualTo(ToolResult.NONE);
  }

  @Test
  void withoutAutoBulldozeTheRubbleStaysInPlace() {
    City city = TownFixture.flatCity(12);
    city.getSettings().toggleAutoBulldoze();
    city.getCityMap().setTile(X, Y, RUBBLE);

    MicropolisTool.ROADS.beginStroke(city.getToolTarget(), X, Y).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(RUBBLE);
  }
}
