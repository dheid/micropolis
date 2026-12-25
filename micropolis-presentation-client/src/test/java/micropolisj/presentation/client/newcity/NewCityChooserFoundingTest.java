package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Founding a city and leaving the "new city" window. */
class NewCityChooserFoundingTest {
  private final List<City> played = new ArrayList<>();
  private final List<String> events = new ArrayList<>();

  private NewCityChooser fromGame(int level) {
    return chooser(/* showCancelOption= */ true, level);
  }

  private NewCityChooser atFirstStart(int level) {
    return chooser(/* showCancelOption= */ false, level);
  }

  private NewCityChooser chooser(boolean showCancelOption, int level) {
    GeneratedMaps maps =
        new GeneratedMaps(
            () -> new City(new Random(1)),
            () -> GameMode.CLASSIC,
            (city, name) -> played.add(city),
            () -> 1L);
    return new NewCityChooser(maps, level, showCancelOption, () -> events.add("left"));
  }

  @Test
  void preselectsTheGivenDifficulty() {
    assertThat(fromGame(2).getLevel()).isEqualTo(2);
  }

  @Test
  void clampsAnInvalidDifficulty() {
    assertThat(fromGame(GameLevel.MAX_LEVEL + 5).getLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void showsADifficultyChosenLater() {
    NewCityChooser chooser = fromGame(GameLevel.MIN_LEVEL);

    chooser.setChosenLevel(GameLevel.MAX_LEVEL);

    assertThat(chooser.getLevel()).isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void foundingHandsOverTheShownMapAtTheSelectedDifficulty() {
    NewCityChooser chooser = fromGame(GameLevel.MIN_LEVEL);
    chooser.setChosenLevel(2);

    chooser.found();

    assertThat(played)
        .extracting(city -> city.getSettings().getOptions().gameLevel())
        .containsExactly(2);
  }

  @Test
  void escapeCancelsWhenOpenedFromTheGame() {
    fromGame(GameLevel.MIN_LEVEL).dismiss();

    assertThat(events).containsExactly("left");
  }

  @Test
  void escapeAtFirstStartFoundsTheShownMap() {
    atFirstStart(GameLevel.MIN_LEVEL).dismiss();

    assertThat(played).hasSize(1);
  }

  @Test
  void escapeAtFirstStartNeverLeaves() {
    atFirstStart(GameLevel.MIN_LEVEL).dismiss();

    assertThat(events).isEmpty();
  }
}
