package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainMenuActionsTest {
  private static final String OPTIONS = "menu.options";
  private static final int FUNDS = 10_000;

  @TempDir private Path autosaves;

  private MainMenuFixture game() {
    return new MainMenuFixture(autosaves);
  }

  @Test
  void switchesAutoGotoOn() {
    MainMenuFixture game = game();

    game.command(OPTIONS, "menu.options.auto_goto").action().run();

    assertThat(game.getCity().getSettings().getOptions().autoGo()).isTrue();
  }

  @Test
  void choosesTheDifficultyFromTheMenu() {
    MainMenuFixture game = game();
    List<MenuEntry> levels = ((MenuGroup) game.group(OPTIONS).entries().get(0)).entries();

    ((MenuCommand) levels.get(levels.size() - 1)).action().run();

    assertThat(game.getSettings().getOptions().difficulty()).isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void quitsFromTheMenu() {
    MainMenuFixture game = game();

    game.command("menu.game", "menu.game.exit").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("exit");
  }

  @Test
  void turningSmoothScalingOffKeepsThePixelsSharp() {
    MainMenuFixture game = game();
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            /* sound= */ true,
            /* announceScenario= */ false,
            InterpolationMode.BILINEAR,
            /* undo= */ false,
            /* pieMenuOn= */ true);

    game.command(OPTIONS, "menu.options.smooth_scaling").action().run();

    assertThat(game.getSettings().getOptions().interpolation())
        .isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void opensTheChosenSampleCity() {
    MainMenuFixture game = game();
    game.getPrompts().setSampleToOpen(Optional.of(SampleCity.SENRI));
    City before = game.getHost().city();

    game.command("menu.game", "menu.game.samples").action().run();

    assertThat(game.getHost().city()).isNotSameAs(before);
  }

  @Test
  void undoRefundsTheLastStroke() {
    MainMenuFixture game = game();
    City city = game.getCity();
    city.getBudget().setTotalFunds(FUNDS);
    game.getStrokes().apply(MicropolisTool.PARK.beginStroke(city.getToolTarget(), 30, 30));
    game.getState()
        .showOptions(
            city.getSettings().getOptions(),
            /* sound= */ true,
            /* announceScenario= */ false,
            InterpolationMode.BILINEAR,
            /* undo= */ true,
            /* pieMenuOn= */ true);

    game.command("menu.edit", "menu.edit.undo").action().run();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(FUNDS);
  }
}
