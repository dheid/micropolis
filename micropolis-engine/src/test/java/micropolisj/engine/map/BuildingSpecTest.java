package micropolisj.engine.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class BuildingSpecTest {

  private static TileSpec parse(int tileNumber, String spec, Properties recipe) {
    TileSpec ts = TileSpec.parse(tileNumber, "t", spec, recipe);
    ts.resolveReferences();
    return ts;
  }

  @Test
  void buildingMembersSurroundTheCenterTile() {
    TileSpec ts = parse(200, "img (building=3x3)", new Properties());

    assertThat(Objects.requireNonNull(ts.getBuildingInfo()).members())
        .containsExactly(196, 197, 198, 199, 200, 201, 202, 203, 204);
  }

  @Test
  void buildingSizeComesFromTheAttribute() {
    assertThat(parse(1, "img (building=4x2)", new Properties()).getBuildingSize())
        .isEqualTo(new CityDimension(4, 2));
  }

  @Test
  void dimensionIsPrintedAsWidthByHeight() {
    assertThat(new CityDimension(4, 2)).hasToString("4x2");
  }

  @Test
  void locationIsPrintedAsCoordinates() {
    assertThat(new CityLocation(4, 2)).hasToString("(4,2)");
  }

  @Test
  void laterAttributeOverridesInheritedOne() {
    Properties recipe = new Properties();
    recipe.setProperty("house", "(population=5)");

    assertThat(parse(1, "img (house) (population=9)", recipe).getPopulation()).isEqualTo(9);
  }

  @Test
  void attributeNamingARecipeEntryInheritsItsAttributes() {
    Properties recipe = new Properties();
    recipe.setProperty("house", "(population=5)");

    assertThat(parse(1, "img (house)", recipe).getPopulation()).isEqualTo(5);
  }
}
