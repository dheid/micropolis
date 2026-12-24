package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Set;
import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

class ViewSurveyTest {
  private static final int WOODS = 37;
  private static final int WATER = 2;
  private static final Set<TileGroup> TREES = Set.of(TileGroup.WOODS);

  private final StagedCity city = new StagedCity();
  private final ViewSurvey survey = new ViewSurvey();

  private float woodsIn(int column, int columns) {
    survey.count(city, new CityRect(column, 0, columns, 20));
    return survey.share(TREES);
  }

  @Test
  void countsHalfAViewOfWoods() {
    city.build(WOODS, 0, 10);

    assertThat(woodsIn(0, 20)).isCloseTo(0.5f, within(0.001f));
  }

  @Test
  void countsNothingOutsideTheView() {
    city.build(WOODS, 0, 10);

    assertThat(woodsIn(10, 20)).isZero();
  }

  @Test
  void countsTheMiddleOfTheViewMoreThanItsEdges() {
    city.build(WOODS, 5, 15);

    // the inner half of the columns has the weights from 0.7 to 1, the outer one those from 0.4
    assertThat(woodsIn(0, 20)).isCloseTo(0.607f, within(0.01f));
  }

  @Test
  void addsUpTheGroups() {
    city.build(WOODS, 0, 10);
    city.build(WATER, 10, 120);
    survey.count(city, new CityRect(0, 0, 20, 20));

    assertThat(survey.share(Set.of(TileGroup.WOODS, TileGroup.WATER))).isCloseTo(1, within(0.001f));
  }

  @Test
  void startsEachCountAnew() {
    city.buildEverywhere(WOODS);
    woodsIn(0, 20);
    city.buildEverywhere(WATER);

    assertThat(woodsIn(0, 20)).isZero();
  }

  @Test
  void sharesNothingOfAViewThatIsNotLaidOutYet() {
    city.buildEverywhere(WOODS);

    assertThat(woodsIn(0, 0)).isZero();
  }

  @Test
  void stopsAtTheEdgeOfTheMap() {
    city.build(WOODS, 110, 120);

    assertThat(woodsIn(110, 20)).isCloseTo(1, within(0.001f));
  }
}
