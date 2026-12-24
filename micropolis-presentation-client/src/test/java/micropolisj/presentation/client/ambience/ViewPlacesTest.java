package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.Set;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

/** What a survey tells about single places and the overlays of the view. */
class ViewPlacesTest {
  private static final int WOODS = 37;
  private static final Set<TileGroup> TREES = Set.of(TileGroup.WOODS);

  private final StagedCity city = new StagedCity();
  private final ViewSurvey survey = new ViewSurvey();

  @Test
  void averagesAnOverlayOverTheView() {
    survey.count(city, new CityRect(0, 0, 20, 20));

    assertThat(survey.average(new StagedOverlay(() -> 70))).isEqualTo(70);
  }

  @Test
  void findsAPlaceOfAGroup() {
    city.build(WOODS, 7, 8);
    survey.count(city, new CityRect(0, 0, 20, 20));

    assertThat(survey.anyPlace(city, TREES, new Random(1))).map(CityLocation::getX).contains(7);
  }

  @Test
  void findsDifferentPlacesOfAGroup() {
    city.buildEverywhere(WOODS);
    survey.count(city, new CityRect(0, 0, 20, 20));
    Random random = new Random(1);

    assertThat(survey.anyPlace(city, TREES, random))
        .isNotEqualTo(survey.anyPlace(city, TREES, random));
  }
}
