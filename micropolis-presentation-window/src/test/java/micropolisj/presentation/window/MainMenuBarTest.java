package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JMenu;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class MainMenuBarTest {
  private static final String GAME = "menu.game";
  private static final String OPTIONS = "menu.options";

  private final MenuBarFixture fixture = new MenuBarFixture();

  @Test
  void hidesTheSecretsBeforeTheFirstIsFound() {
    assertThat(fixture.item("menu.help", "menu.help.secrets").isVisible()).isFalse();
  }

  @Test
  void opensTheSecretsOnceOneIsFound() {
    fixture.getBar().setSecretsVisible(true);

    fixture.item("menu.help", "menu.help.secrets").doClick();

    assertThat(fixture.getWindows().getOpened()).containsExactly("secrets");
  }

  @Test
  void asksForANewCityWhenNothingIsLost() {
    fixture.item(GAME, "menu.game.new").doClick();

    assertThat(fixture.getWindows().getOpened()).containsExactly("new");
  }

  @Test
  void keepsTheCityWhenThePlayerCancelsForANewOne() {
    fixture.getGame().getChanges().playerActed();
    fixture.item(GAME, "menu.game.new").doClick();

    assertThat(fixture.getWindows().getOpened()).isEmpty();
  }

  @Test
  void leavesTheSpeedToTheControlsOfTheWindow() {
    assertThat(fixture.getBar().getSubElements())
        .extracting(menu -> ((JMenu) menu.getComponent()).getText())
        .doesNotContain(GuiStrings.STRINGS.getString("speed"));
  }

  @Test
  void switchesAutoGotoOn() {
    fixture.item(OPTIONS, "menu.options.auto_goto").doClick();

    assertThat(fixture.getGame().city().getSettings().getOptions().autoGo()).isTrue();
  }

  @Test
  void zoomsInFromTheMenu() {
    int before = fixture.getGame().getMap().getView().getTileSize();

    fixture.item(OPTIONS, "menu.options.zoom_in").doClick();

    assertThat(fixture.getGame().getMap().getView().getTileSize()).isGreaterThan(before);
  }

  @Test
  void choosesTheDifficultyFromTheMenu() {
    JMenu levels = (JMenu) fixture.item(OPTIONS, "menu.difficulty");
    levels.getItem(levels.getItemCount() - 1).doClick();

    assertThat(fixture.getGame().getSettings().getOptions().difficulty())
        .isEqualTo(GameLevel.MAX_LEVEL);
  }

  @Test
  void hasNoWindowsMenuAsThePanelsUnfoldInTheWindowAndTheBudgetOpensFromTheStatusBar() {
    // game, edit, options, disasters and help
    assertThat(fixture.getBar().getSubElements()).hasSize(5);
  }

  @Test
  void ticksTheOptionsOfTheCity() {
    fixture
        .getBar()
        .showOptions(
            fixture.getGame().city().getSettings().getOptions(),
            /* soundOn= */ true,
            /* announcesScenario= */ false,
            InterpolationMode.NEAREST_NEIGHBOR,
            /* undo= */ false);

    assertThat(fixture.item(OPTIONS, "menu.options.auto_budget").isSelected())
        .isEqualTo(fixture.getGame().city().getSettings().getOptions().autoBudget());
  }
}
