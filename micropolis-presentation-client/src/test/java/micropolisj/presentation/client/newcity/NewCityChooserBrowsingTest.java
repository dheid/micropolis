package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Browsing the maps offered for a new city. */
class NewCityChooserBrowsingTest {
  private static NewCityChooser chooser() {
    GeneratedMaps maps =
        new GeneratedMaps(
            () -> new City(new Random(1)), () -> GameMode.CLASSIC, (city, name) -> {}, () -> 1L);
    return new NewCityChooser(maps, GameLevel.MIN_LEVEL, /* showCancelOption= */ true, () -> {});
  }

  @Test
  void thereIsNothingBeforeTheFirstMap() {
    assertThat(chooser().hasPrevious()).isFalse();
  }

  @Test
  void thereIsNoMapReadyBeforeTheFirstNextClick() {
    assertThat(chooser().hasNextReady()).isFalse();
  }

  @Test
  void aGeneratedMapBecomesTheShownOne() {
    NewCityChooser chooser = chooser();
    NewMap second = chooser.generateMap();

    chooser.showGenerated(second);

    assertThat(chooser.getShownMap()).isSameAs(second);
  }

  @Test
  void goingBackShowsTheFirstMapAgain() {
    NewCityChooser chooser = chooser();
    NewMap first = chooser.getShownMap();
    chooser.showGenerated(chooser.generateMap());

    chooser.showPrevious();

    assertThat(chooser.getShownMap()).isSameAs(first);
  }

  @Test
  void goingForwardAgainShowsTheSameSecondMap() {
    NewCityChooser chooser = chooser();
    NewMap second = chooser.generateMap();
    chooser.showGenerated(second);
    chooser.showPrevious();

    chooser.showReadyNext();

    assertThat(chooser.getShownMap()).isSameAs(second);
  }

  @Test
  void afterGoingBackTheNextMapIsReady() {
    NewCityChooser chooser = chooser();
    chooser.showGenerated(chooser.generateMap());
    chooser.showPrevious();

    assertThat(chooser.hasNextReady()).isTrue();
  }

  @Test
  void aGeneratedMapIsAnotherOne() {
    NewCityChooser chooser = chooser();

    assertThat(chooser.generateMap()).isNotSameAs(chooser.getShownMap());
  }
}
