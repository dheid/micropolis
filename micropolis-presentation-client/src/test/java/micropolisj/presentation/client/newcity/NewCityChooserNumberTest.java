package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The number of the map shown while browsing the maps for a new city. */
class NewCityChooserNumberTest {
  private static NewCityChooser chooser() {
    GeneratedMaps maps =
        new GeneratedMaps(
            () -> new City(new Random(1)), () -> GameMode.CLASSIC, (city, name) -> {}, () -> 1L);
    return new NewCityChooser(maps, GameLevel.MIN_LEVEL, /* showCancelOption= */ true, () -> {});
  }

  @Test
  void theFirstMapIsNumberOne() {
    assertThat(chooser().getMapNumber()).isEqualTo(1);
  }

  @Test
  void aGeneratedMapIsNumberTwo() {
    NewCityChooser chooser = chooser();

    chooser.showGenerated(chooser.generateMap());

    assertThat(chooser.getMapNumber()).isEqualTo(2);
  }

  @Test
  void goingBackCountsDown() {
    NewCityChooser chooser = chooser();
    chooser.showGenerated(chooser.generateMap());

    chooser.showPrevious();

    assertThat(chooser.getMapNumber()).isEqualTo(1);
  }

  @Test
  void goingForwardOverAGeneratedMapCountsUp() {
    NewCityChooser chooser = chooser();
    chooser.showGenerated(chooser.generateMap());
    chooser.showPrevious();

    chooser.showReadyNext();

    assertThat(chooser.getMapNumber()).isEqualTo(2);
  }

  @Test
  void thereIsNoNumberBeforeOne() {
    NewCityChooser chooser = chooser();

    chooser.showPrevious();

    assertThat(chooser.getMapNumber()).isEqualTo(1);
  }
}
