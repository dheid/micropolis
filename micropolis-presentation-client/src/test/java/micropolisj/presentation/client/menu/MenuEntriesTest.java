package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.keys.Shortcut;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MenuEntriesTest {
  private static final String GAME = "menu.game";
  private static final String OPTIONS = "menu.options";
  private static final String VIEW = "menu.view";

  @TempDir private Path autosaves;

  private MainMenuFixture fixture() {
    return new MainMenuFixture(autosaves);
  }

  private static void show(MainMenuFixture game, boolean sound, InterpolationMode interpolation) {
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults().withSound(sound),
            interpolation);
  }

  @Test
  void takesTheShortcutOfTheBundle() {
    assertThat(fixture().command(GAME, "menu.game.save_as").shortcut())
        .isEqualTo(new Shortcut("S", /* control= */ true, /* shift= */ true, /* alt= */ false));
  }

  @ParameterizedTest
  @CsvSource({
    "menu.game, menu.game.quit, ctrl Q",
    "menu.game, menu.game.settings, ctrl COMMA",
    "menu.view, menu.view.zoom_in, PLUS"
  })
  void hasTheStandardShortcut(String menu, String entry, String keys) {
    assertThat(fixture().command(menu, entry).shortcut()).isEqualTo(Shortcut.parse(keys));
  }

  @Test
  void ticksTheScenarioAnnouncementWhenItIsOn() {
    MainMenuFixture game = fixture();
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults().withAnnounceScenario(true),
            InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(game.command(OPTIONS, "menu.options.announce_scenario").selected()).isTrue();
  }

  @Test
  void takesTheMnemonicOfTheBundle() {
    assertThat(fixture().command(GAME, "menu.game.new").mnemonic()).isEqualTo('N');
  }

  @Test
  void givesTheSamplesTheShiftedOpenKey() {
    assertThat(fixture().command(GAME, "menu.game.samples").shortcut())
        .isEqualTo(Shortcut.parse("ctrl shift O"));
  }

  @Test
  void ticksTheSoundOption() {
    MainMenuFixture game = fixture();
    show(game, /* sound= */ true, InterpolationMode.NEAREST_NEIGHBOR);

    assertThat(game.command(OPTIONS, "menu.options.sound").selected()).isTrue();
  }

  @Test
  void ticksSmoothScalingForBilinearInterpolation() {
    MainMenuFixture game = fixture();
    show(game, /* sound= */ true, InterpolationMode.BILINEAR);

    assertThat(game.command(VIEW, "menu.view.smooth_scaling").selected()).isTrue();
  }
}
