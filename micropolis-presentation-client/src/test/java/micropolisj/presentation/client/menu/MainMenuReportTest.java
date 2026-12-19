package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainMenuReportTest {

  @TempDir private Path autosaves;

  @Test
  void opensTheProblemReport() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command("menu.help", "menu.help.report").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("report");
  }
}
