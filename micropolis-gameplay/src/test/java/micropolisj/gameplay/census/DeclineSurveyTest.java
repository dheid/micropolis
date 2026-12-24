package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

class DeclineSurveyTest {

  private final CountGrid years = new CountGrid(20, 15);

  @Test
  void namesTheMiddleOfTheCenterCellOfADistrictOfNineCells() {
    years.fill(4, 6, 3, 3, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).contains(new CityLocation(10, 14));
  }

  @Test
  void overlooksADistrictOfSevenCells() {
    years.fill(4, 6, 7, 1, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).isEmpty();
  }

  @Test
  void overlooksCellsThatFellForOnlyTwoYears() {
    years.fill(4, 6, 3, 3, 2);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).isEmpty();
  }

  @Test
  void doesNotJoinCellsThatTouchOnlyAtACorner() {
    years.fill(0, 0, 2, 2, 3);
    years.fill(2, 2, 2, 2, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).isEmpty();
  }

  @Test
  void prefersTheLargerDistrict() {
    years.fill(0, 0, 8, 1, 3);
    years.fill(10, 10, 9, 1, 4);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).contains(new CityLocation(28, 20));
  }

  @Test
  void prefersOfTwoEqualDistrictsTheOneThatStartsInTheUpperRow() {
    years.fill(0, 5, 8, 1, 3);
    years.fill(10, 2, 1, 8, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).contains(new CityLocation(20, 10));
  }

  @Test
  void picksOfEquallyCentralCellsTheOneInTheSmallestRowAndColumn() {
    years.fill(2, 2, 4, 2, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).contains(new CityLocation(6, 4));
  }

  @Test
  void picksACellOfADistrictThatDoesNotCoverItsOwnMean() {
    years.fill(0, 0, 5, 1, 3);
    years.fill(0, 1, 1, 4, 3);
    years.fill(4, 1, 1, 4, 3);

    assertThat(DeclineSurvey.centerOfLargestDistrict(years)).contains(new CityLocation(4, 0));
  }
}
