package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The switch of the music in the classic mode shows the setting of the same name. */
class MusicMenuTest {
  private static final String OPTIONS = "menu.options";
  private static final String CLASSIC_MODE_MUSIC = "menu.options.classic_mode_music";

  @TempDir private Path autosaves;

  private MenuCommand shownFor(GameOptions stored) {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getState()
        .showOptions(game.getCity().getSettings().getOptions(), stored, InterpolationMode.BILINEAR);
    return game.command(OPTIONS, CLASSIC_MODE_MUSIC);
  }

  @Test
  void isTickedOnceTheClassicModeHasMusic() {
    assertThat(shownFor(GameOptions.defaults().withClassicModeMusic(true)).selected()).isTrue();
  }

  @Test
  void isNotTickedAtFirst() {
    assertThat(shownFor(GameOptions.defaults()).selected()).isFalse();
  }

  @Test
  void isOnOfferWhileTheMusicIsOn() {
    assertThat(shownFor(GameOptions.defaults()).enabled()).isTrue();
  }

  @Test
  void isNotOnOfferWhileTheMusicIsOff() {
    assertThat(shownFor(GameOptions.defaults().withMusic(false)).enabled()).isFalse();
  }

  @Test
  void switchesTheMusicOfTheClassicModeOn() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command(OPTIONS, CLASSIC_MODE_MUSIC).action().run();

    assertThat(game.getSettings().getOptions().classicModeMusic()).isTrue();
  }
}
