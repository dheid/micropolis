package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ContactShadeTest {
  @Test
  void thereIsNoShadeBetweenTwoTilesOfTheSameHeight() {
    assertThat(ContactShade.shadeOf(0)).isZero();
  }

  @Test
  void aLowerNeighborCastsNoShade() {
    assertThat(ContactShade.shadeOf(-80)).isZero();
  }

  @Test
  void aDifferenceOfSixtyFourGivesTheFullShade() {
    assertThat(ContactShade.shadeOf(ContactShade.FULL_AT)).isEqualTo(ContactShade.MAX_SHADE);
  }

  @Test
  void aGreaterDifferenceGivesNoMoreThanTheFullShade() {
    assertThat(ContactShade.shadeOf(TileHeights.MAX_HEIGHT)).isEqualTo(ContactShade.MAX_SHADE);
  }

  @Test
  void halfTheDifferenceGivesHalfTheShade() {
    assertThat(ContactShade.shadeOf(ContactShade.FULL_AT / 2))
        .isEqualTo(ContactShade.MAX_SHADE / 2);
  }

  @Test
  void theEdgeOfTheWaterGivesAFaintShade() {
    assertThat(ContactShade.shoreShade()).isBetween(0.01f, ContactShade.MAX_SHADE / 2);
  }

  @Test
  void woodsCastNoContactShadeBecauseTheirEdgeIsRaggedAndFlat() {
    assertThat(ContactShade.castHeight(TileHeights.heightOf(WOODS_LOW))).isZero();
  }

  @Test
  void aTreeAloneCastsNoContactShade() {
    assertThat(ContactShade.castHeight(TileHeights.TREE_HEIGHT)).isZero();
  }

  @Test
  void aHouseCastsItsOwnHeight() {
    assertThat(ContactShade.castHeight(TileHeights.heightOf(LHTHR)))
        .isEqualTo(TileHeights.heightOf(LHTHR));
  }

  @Test
  void aPowerPlantCastsItsOwnHeight() {
    assertThat(ContactShade.castHeight(TileHeights.heightOf(NUCLEAR)))
        .isEqualTo(TileHeights.heightOf(NUCLEAR));
  }
}
