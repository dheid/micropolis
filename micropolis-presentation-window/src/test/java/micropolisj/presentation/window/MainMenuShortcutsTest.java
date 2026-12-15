package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.KeyStroke;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MainMenuShortcutsTest {

  private final MenuBarFixture fixture = new MenuBarFixture();

  @ParameterizedTest
  @CsvSource({
    "menu.game, menu.game.save_as, ctrl shift S",
    "menu.game, menu.game.exit, ctrl Q",
    "menu.options, menu.options.settings, ctrl COMMA"
  })
  void hasTheStandardShortcut(String menu, String entry, String keys) {
    assertThat(fixture.item(menu, entry).getAccelerator()).isEqualTo(KeyStroke.getKeyStroke(keys));
  }
}
