package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.KeyStroke;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MainMenuShortcutsTest {
  private static final String SPEED = "menu.speed";

  private final MenuBarFixture fixture = new MenuBarFixture();

  @ParameterizedTest
  @CsvSource({
    "menu.game, menu.game.save_as, ctrl shift S",
    "menu.game, menu.game.exit, ctrl Q",
    "menu.options, menu.options.settings, ctrl COMMA",
    "menu.speed, menu.speed.PAUSED, 0",
    "menu.speed, menu.speed.SUPER_SLOW, 1",
    "menu.speed, menu.speed.SLOW, 2",
    "menu.speed, menu.speed.NORMAL, 3",
    "menu.speed, menu.speed.FAST, 4",
    "menu.speed, menu.speed.SUPER_FAST, 5"
  })
  void hasTheStandardShortcut(String menu, String entry, String keys) {
    assertThat(fixture.item(menu, entry).getAccelerator()).isEqualTo(KeyStroke.getKeyStroke(keys));
  }

  @Test
  void pausesTheGame() {
    fixture.item(SPEED, "menu.speed.PAUSED").doClick();

    assertThat(fixture.getGame().city().getSettings().getOptions().simSpeed())
        .isEqualTo(Speed.PAUSED);
  }

  @Test
  void resumesAtTheSpeedFromBeforeThePause() {
    fixture.item(SPEED, "menu.speed.FAST").doClick();
    fixture.item(SPEED, "menu.speed.PAUSED").doClick();
    fixture.item(SPEED, "menu.speed.PAUSED").doClick();

    assertThat(fixture.getGame().city().getSettings().getOptions().simSpeed())
        .isEqualTo(Speed.FAST);
  }
}
