package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** How a lesson ends before its last step. */
class TutorialEndTest {
  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();

  private EndReason reason() {
    return tutorial.getEnd().orElseThrow().reason();
  }

  @Test
  void endsWhenThePlayerStopsIt() {
    town.start(SampleLesson.WHOLE);

    tutorial.stop();

    assertThat(reason()).isEqualTo(EndReason.STOPPED);
  }

  @Test
  void showsNoStepAfterTheEnd() {
    town.start(SampleLesson.WHOLE);

    tutorial.stop();

    assertThat(tutorial.getStep()).isEmpty();
  }

  @Test
  void endsWhenAnotherCityIsPlayed() {
    town.start(SampleLesson.WHOLE);

    tutorial.cityReplaced();

    assertThat(reason()).isEqualTo(EndReason.CITY_REPLACED);
  }

  @Test
  void endsWhenTheCityLeavesTheModernMode() {
    town.start(SampleLesson.WHOLE);

    town.getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(reason()).isEqualTo(EndReason.MODERN_RULES_LEFT);
  }

  @Test
  void endsWhenARuleOfTheModernModeIsSwitchedOff() {
    town.start(SampleLesson.WHOLE);

    town.getCity().getSettings().switchRule(CityRule.WIND_POWER, /* on= */ false);

    assertThat(reason()).isEqualTo(EndReason.MODERN_RULES_LEFT);
  }

  @Test
  void goesOnWhenAnotherOptionChanges() {
    town.start(SampleLesson.WHOLE);

    town.getCity().getSettings().toggleDisasters();

    assertThat(tutorial.getStep()).isPresent();
  }

  @Test
  void hasNoEndWithoutALesson() {
    tutorial.cityReplaced();

    assertThat(tutorial.getEnd()).isEmpty();
  }

  @Test
  void refusesACityWithoutAllRules() {
    town.getCity().getSettings().switchRule(CityRule.WIND_POWER, /* on= */ false);

    assertThatIllegalArgumentException().isThrownBy(() -> town.start(SampleLesson.WHOLE));
  }

  @Test
  void forgetsTheEndOnceThePlayerHasReadIt() {
    town.start(SampleLesson.WHOLE);
    tutorial.stop();

    tutorial.closeEnd();

    assertThat(tutorial.getEnd()).isEmpty();
  }
}
