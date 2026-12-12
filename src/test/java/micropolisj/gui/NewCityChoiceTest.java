package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class NewCityChoiceTest {
  private final GameFixture game = new GameFixture();
  private final List<String> closed = new ArrayList<>();
  private final NewCityChoice choice =
      new NewCityChoice(game.settings, game.files, game.prompts, () -> closed.add("closed"));

  @Test
  void playingClosesTheDialog() {
    choice.play(game.city);

    assertThat(closed).hasSize(1);
  }

  @Test
  void playingPreselectsTheDifficultyNextTime() {
    game.city.setGameLevel(2);
    choice.play(game.city);

    assertThat(game.settings.options().difficulty()).isEqualTo(2);
  }

  @Test
  void staysOpenWhenNoCityIsLoaded() {
    choice.load();

    assertThat(closed).isEmpty();
  }
}
