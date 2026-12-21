package micropolisj.presentation.client.maplook.light;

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
}
