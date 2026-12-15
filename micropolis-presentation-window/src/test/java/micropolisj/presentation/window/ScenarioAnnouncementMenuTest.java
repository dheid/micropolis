package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

/** The item of the options menu that lets the player have the goal of a scenario announced. */
class ScenarioAnnouncementMenuTest {
  private static final String ITEM = "menu.options.announce_scenario";

  private final MenuBarFixture fixture = new MenuBarFixture();

  private void show(boolean announcesScenario) {
    fixture
        .getBar()
        .showOptions(
            fixture.getGame().city().getSettings().getOptions(),
            /* soundOn= */ true,
            announcesScenario,
            InterpolationMode.NEAREST_NEIGHBOR,
            /* undo= */ false);
  }

  @Test
  void isTickedWhenTheAnnouncementIsOn() {
    show(true);

    assertThat(fixture.item("menu.options", ITEM).isSelected()).isTrue();
  }

  @Test
  void isNotTickedWhenTheAnnouncementIsOff() {
    show(false);

    assertThat(fixture.item("menu.options", ITEM).isSelected()).isFalse();
  }
}
