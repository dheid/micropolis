package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.Speed;
import micropolisj.subsystem.render.InterpolationMode;
import org.junit.jupiter.api.Test;

class MainMenuBarTest {
  private static final String GAME = "menu.game";
  private static final String OPTIONS = "menu.options";
  private static final String WINDOWS = "menu.windows";
  private static final String SPEED = "menu.speed";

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
  void selectsTheSuperSlowSpeed() {
    fixture.item(SPEED, "menu.speed.SUPER_SLOW").doClick();

    assertThat(fixture.getGame().city().getSettings().getOptions().simSpeed())
        .isEqualTo(Speed.SUPER_SLOW);
  }

  @Test
  void switchesAutoGotoOn() {
    fixture.item(OPTIONS, "menu.options.auto_goto").doClick();

    assertThat(fixture.getGame().city().getSettings().getOptions().autoGo()).isTrue();
  }

  @Test
  void opensTheBudgetWindow() {
    fixture.item(WINDOWS, "menu.windows.budget").doClick();

    assertThat(fixture.getWindows().getOpened()).containsExactly("budget");
  }

  @Test
  void ticksTheOptionsOfTheCity() {
    fixture
        .getBar()
        .showOptions(
            fixture.getGame().city().getSettings().getOptions(),
            /* soundOn= */ true,
            InterpolationMode.NEAREST_NEIGHBOR,
            /* undo= */ false);

    assertThat(fixture.item(OPTIONS, "menu.options.auto_budget").isSelected())
        .isEqualTo(fixture.getGame().city().getSettings().getOptions().autoBudget());
  }
}
