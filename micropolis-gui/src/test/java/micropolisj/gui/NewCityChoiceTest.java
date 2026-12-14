package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.gui.sample.SampleCity;
import org.junit.jupiter.api.Test;

class NewCityChoiceTest {
  private final GameFixture game = new GameFixture();
  private final List<String> closed = new ArrayList<>();
  private final NewCityChoice choice =
      new NewCityChoice(
          game.getSettings(), game.getFiles(), game.getPrompts(), () -> closed.add("closed"));

  @Test
  void playingClosesTheDialog() {
    choice.play(game.city());

    assertThat(closed).hasSize(1);
  }

  @Test
  void playingPreselectsTheDifficultyNextTime() {
    game.city().getSettings().setGameLevel(2);
    choice.play(game.city());

    assertThat(game.getSettings().getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void openingASampleCityClosesTheDialog() {
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.RADIAL));

    choice.loadSample();

    assertThat(closed).hasSize(1);
  }

  @Test
  void staysOpenWhenNoSampleCityIsChosen() {
    choice.loadSample();

    assertThat(closed).isEmpty();
  }

  @Test
  void staysOpenWhenNoCityIsLoaded() {
    choice.load();

    assertThat(closed).isEmpty();
  }
}
