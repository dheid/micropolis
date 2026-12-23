package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.PlayerAction;
import org.junit.jupiter.api.Test;

/** The safety lesson played from the first step to the last. */
class SafetyStepsTest {
  private final PlayedLesson lesson = new PlayedLesson(SafetyLesson.PREPARED, 1);

  private final Map<String, Consumer<PlayedLesson>> actions =
      Map.of(
          "crime_map", played -> played.report(PlayerAction.SHOWED_CRIME_MAP),
          "query", played -> played.report(PlayerAction.ASKED_ABOUT_ZONE),
          "police",
              played -> {
                played.inBudget(city -> city.getBudget().fundPoliceStations(1));
                played.waitFor(12);
              },
          "fire_map", played -> played.report(PlayerAction.SHOWED_FIRE_MAP),
          "fire",
              played -> {
                played.inBudget(city -> city.getBudget().fundFireStations(1));
                played.waitFor(12);
              },
          "evaluation", played -> played.report(PlayerAction.OPENED_EVALUATION));

  @Test
  void completesEveryStepByWhatItAsksFor() {
    List<String> unfinished = new ArrayList<>();
    do {
      String step = lesson.step();
      actions.getOrDefault(step, played -> {}).accept(lesson);
      if (!lesson.isDone()) {
        unfinished.add(step);
      }
    } while (lesson.goesOn());

    assertThat(unfinished).isEmpty();
  }

  @Test
  void leavesThePoliceStepOpenAtTheStart() {
    lesson.skipTo("police");

    assertThat(lesson.isDone()).isFalse();
  }

  @Test
  void leavesTheFireStepOpenAtTheStart() {
    lesson.skipTo("fire");

    assertThat(lesson.isDone()).isFalse();
  }

  @Test
  void saysThatANewPoliceStationNeedsPower() {
    lesson.skipTo("police");

    lesson.use(MicropolisTool.POLICE, 30, 60, 30, 60);
    lesson.run(4);

    assertThat(lesson.textKey()).isEqualTo("tutorial.safety.recovery.police_no_power");
  }

  @Test
  void saysThatANewFireStationNeedsPower() {
    lesson.skipTo("fire");

    lesson.use(MicropolisTool.FIRE, 30, 60, 30, 60);
    lesson.run(4);

    assertThat(lesson.textKey()).isEqualTo("tutorial.safety.recovery.fire_no_power");
  }
}
