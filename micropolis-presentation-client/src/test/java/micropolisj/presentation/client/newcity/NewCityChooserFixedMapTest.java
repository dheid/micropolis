package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A map that is played at one difficulty only is shown beside the generated ones. */
class NewCityChooserFixedMapTest {

  private static final int OWN_LEVEL = 0;
  private static final int FIXED_LEVEL = 2;

  private final List<Integer> playedLevels = new ArrayList<>();
  private final NewCityChooser chooser =
      new NewCityChooser(
          new GeneratedMaps(
              () -> new City(new Random(1)), () -> GameMode.CLASSIC, (city, name) -> {}, () -> 1L),
          OWN_LEVEL,
          /* showCancelOption= */ false,
          () -> {});
  private final NewMap generated = chooser.getShownMap();
  private final NewMap fixed = new NewMap(generated.map(), generated.shares(), playedLevels::add);

  private void showFixed() {
    chooser.setFixedMap(new FixedMap(fixed, FIXED_LEVEL));
  }

  @Test
  void showsTheFixedMap() {
    showFixed();

    assertThat(chooser.getShownMap()).isSameAs(fixed);
  }

  @Test
  void showsTheDifficultyOfTheFixedMap() {
    showFixed();

    assertThat(chooser.getLevel()).isEqualTo(FIXED_LEVEL);
  }

  @Test
  void bringsBackTheMapShownBefore() {
    showFixed();

    chooser.setFixedMap(null);

    assertThat(chooser.getShownMap()).isSameAs(generated);
  }

  @Test
  void bringsBackTheDifficultyChosenBefore() {
    showFixed();

    chooser.setFixedMap(null);

    assertThat(chooser.getLevel()).isEqualTo(OWN_LEVEL);
  }

  @Test
  void keepsADifficultyChangedInTheSettingsForLater() {
    showFixed();
    chooser.setChosenLevel(1);

    chooser.setFixedMap(null);

    assertThat(chooser.getLevel()).isEqualTo(1);
  }

  @Test
  void foundsTheFixedMapAtItsDifficulty() {
    showFixed();

    chooser.found();

    assertThat(playedLevels).containsExactly(FIXED_LEVEL);
  }
}
