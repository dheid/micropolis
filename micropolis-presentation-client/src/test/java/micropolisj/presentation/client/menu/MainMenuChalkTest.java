package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainMenuChalkTest {
  private static final String OPTIONS = "menu.options";
  private static final String OVERLAY = "menu.options.chalk_overlay";

  @TempDir private Path autosaves;

  @Test
  void showsTheChalkOverlayTicked() {
    assertThat(new MainMenuFixture(autosaves).command(OPTIONS, OVERLAY).selected()).isTrue();
  }

  @Test
  void hidesTheChalkOnAChoiceOfTheTickedItem() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command(OPTIONS, OVERLAY).action().run();

    assertThat(game.getChalk().isShown()).isFalse();
  }

  @Test
  void drawsTheMenuAgainWhenTheOverlayChanges() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    List<String> calls = new ArrayList<>();
    game.getMenu().subscribe(() -> calls.add("again"));

    game.getChalk().showOverlay(false);

    assertThat(calls).containsExactly("again");
  }
}
