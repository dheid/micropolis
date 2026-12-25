package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** While a fixed map is on its way, founding waits for it instead of taking another map. */
class NewCityChooserAwaitedMapTest {

  private static final int OWN_LEVEL = 0;
  private static final int FIXED_LEVEL = 2;
  private static final String OWN = "own";
  private static final String FIXED = "fixed";

  private final List<String> founded = new ArrayList<>();
  private final NewMap generated =
      new GeneratedMaps(
              () -> new City(new Random(1)), () -> GameMode.CLASSIC, (city, name) -> {}, () -> 1L)
          .get();
  private final NewCityChooser chooser =
      new NewCityChooser(
          () -> new NewMap(generated.map(), generated.shares(), level -> founded.add(OWN)),
          OWN_LEVEL,
          /* showCancelOption= */ false,
          () -> {});
  private final FixedMap fixed =
      new FixedMap(
          new NewMap(generated.map(), generated.shares(), level -> founded.add(FIXED)),
          FIXED_LEVEL);

  @Test
  void foundsNoOtherMapMeanwhile() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);

    chooser.found();

    assertThat(founded).isEmpty();
  }

  @Test
  void foundsTheAwaitedMapOnceItIsThere() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);
    chooser.found();

    chooser.setFixedMap(fixed);

    assertThat(founded).containsExactly(FIXED);
  }

  @Test
  void waitsAlsoWhenTheWindowIsClosedAtTheFirstStart() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);
    chooser.dismiss();

    chooser.setFixedMap(fixed);

    assertThat(founded).containsExactly(FIXED);
  }

  @Test
  void foundsNothingByItselfWithoutAPress() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);

    chooser.setFixedMap(fixed);

    assertThat(founded).isEmpty();
  }

  @Test
  void forgetsThePressWhenThePlayerLeavesTheAwaitedMap() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);
    chooser.found();
    chooser.setFixedMap(null);

    chooser.setFixedMap(fixed);

    assertThat(founded).isEmpty();
  }

  @Test
  void foundsAtOnceAgainAfterThePlayerLeftTheAwaitedMap() {
    chooser.setAwaitingFixedMap(/* awaitingFixedMap= */ true);
    chooser.setFixedMap(null);

    chooser.found();

    assertThat(founded).containsExactly(OWN);
  }
}
