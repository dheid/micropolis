package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.CityRect;
import org.junit.jupiter.api.Test;

/** Previews, zone queries and the properties of the tools, none of which change the city. */
class ToolInformationTest {

  private static ToolPreview previewZone(Micropolis city) {
    return MicropolisTool.RESIDENTIAL.beginStroke(city.getToolTarget(), 30, 30).getPreview();
  }

  @Test
  void toolHasAPreview() {
    assertThat(previewZone(TestTown.flatCity(1))).isNotNull();
  }

  @Test
  void previewDoesNotChangeTheMap() {
    Micropolis city = TestTown.flatCity(1);

    previewZone(city);

    assertThat(city.getCityMap().getTile(30, 30)).isEqualTo(DIRT);
  }

  @Test
  void previewCostsNothing() {
    Micropolis city = TestTown.flatCity(1);
    int funds = city.getBudget().getTotalFunds();

    previewZone(city);

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void queryZoneStatusDescribesABuilding() {
    Micropolis city = TestTown.town(1);

    assertThat(city.getZoneQuery().statusAt(25, 23))
        .isNotNull()
        .satisfies(status -> assertThat(status.getLandValue()).isGreaterThanOrEqualTo(0));
  }

  @Test
  void toolSizesAreBetweenOneAndSixTiles() {
    assertThat(MicropolisTool.values())
        .extracting(MicropolisTool::getSize)
        .allSatisfy(size -> assertThat(size).isBetween(1, 6));
  }

  @Test
  void aSmallToolCoversTheTileItIsUsedOn() {
    assertThat(MicropolisTool.ROADS.areaAt(10, 20)).isEqualTo(new CityRect(10, 20, 1, 1));
  }

  @Test
  void aLargeToolIsBuiltAroundTheTileItIsUsedOn() {
    assertThat(MicropolisTool.RESIDENTIAL.areaAt(10, 20)).isEqualTo(new CityRect(9, 19, 3, 3));
  }

  @Test
  void toolCostsAreNeverNegative() {
    assertThat(MicropolisTool.values())
        .extracting(MicropolisTool::getCost)
        .allSatisfy(cost -> assertThat(cost).isNotNegative());
  }
}
