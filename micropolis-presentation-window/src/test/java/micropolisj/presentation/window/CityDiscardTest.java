package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import micropolisj.presentation.client.prompt.SaveChoice;
import org.junit.jupiter.api.Test;

/** Asking before an unsaved city is discarded. */
class CityDiscardTest {
  private final GameFixture game = new GameFixture();

  @Test
  void discardsAnUnchangedCityWithoutAsking() {
    game.getFiles().mayDiscard();

    assertThat(game.getPrompts().getShown()).isEmpty();
  }

  @Test
  void keepsAChangedCityWhenThePlayerCancels() {
    game.getChanges().playerActed();

    assertThat(game.getFiles().mayDiscard()).isFalse();
  }

  @Test
  void discardsAChangedCityWhenThePlayerSaysSo() {
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.DISCARD);

    assertThat(game.getFiles().mayDiscard()).isTrue();
  }

  @Test
  void opensNoRecentCityWhenThePlayerCancels() {
    game.getChanges().playerActed();

    assertThat(game.getFiles().openRecent(new File("recent.cty"))).isFalse();
  }

  @Test
  void keepsAChangedCityWhenSavingIsAbandoned() {
    game.getChanges().playerActed();
    game.getPrompts().setSaveChoice(SaveChoice.SAVE);

    assertThat(game.getFiles().mayDiscard()).isFalse();
  }
}
