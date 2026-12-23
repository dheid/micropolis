package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.PlayerAction;
import org.junit.jupiter.api.Test;

/** The pollution and traffic lesson played from the first step to the last. */
class SmogStepsTest {
  private static final String RELIEVE = "relieve";

  private final PlayedLesson lesson = new PlayedLesson(SmogLesson.PREPARED, 1);

  private final Map<String, Consumer<PlayedLesson>> actions =
      Map.of(
          "pollution_map",
          played -> played.report(PlayerAction.SHOWED_POLLUTION_MAP),
          "query",
          played -> played.report(PlayerAction.ASKED_ABOUT_ZONE),
          "clean_power",
          played -> {
            played.use(MicropolisTool.SOLAR, 74, 44, 74, 44);
            played.use(MicropolisTool.WIRE, 63, 44, 72, 44);
            played.waitFor(1);
          },
          "remove_coal",
          played -> {
            played.use(MicropolisTool.BULLDOZER, 35, 46, 35, 46);
            played.use(MicropolisTool.BULLDOZER, 42, 41, 42, 41);
            played.waitFor(12);
          },
          "traffic_map",
          played -> played.report(PlayerAction.SHOWED_TRAFFIC_MAP),
          RELIEVE,
          played -> {
            played.use(MicropolisTool.ROADS, 51, 48, 60, 48);
            played.waitFor(PlayedLesson.WEEKS_A_YEAR);
          },
          "evaluation",
          played -> played.report(PlayerAction.OPENED_EVALUATION));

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
  void leavesTheRoadStepOpenWhileNothingWasBuilt() {
    lesson.skipTo(RELIEVE);
    lesson.run(PlayedLesson.WEEKS_A_YEAR);

    assertThat(lesson.isDone()).isFalse();
  }

  @Test
  void saysThatTheHomesLostTheirPower() {
    lesson.skipTo("remove_coal");

    lesson.use(MicropolisTool.BULLDOZER, 35, 46, 35, 46);
    lesson.use(MicropolisTool.BULLDOZER, 42, 41, 42, 41);
    lesson.run(2);

    assertThat(lesson.textKey()).isEqualTo("tutorial.smog.recovery.no_power");
  }

  @Test
  void saysThatAStationNeedsPower() {
    lesson.skipTo(RELIEVE);

    lesson.use(MicropolisTool.TRAIN_STATION, 46, 38, 46, 38);
    lesson.run(2);

    assertThat(lesson.textKey()).isEqualTo("tutorial.smog.recovery.station_no_power");
  }

  @Test
  void saysToBuildAgainWhereTheRoadWasTakenAway() {
    lesson.skipTo(RELIEVE);

    for (int x = 52; x <= 59; x++) {
      lesson.use(MicropolisTool.BULLDOZER, x, 50, x, 50);
    }

    assertThat(lesson.textKey()).isEqualTo("tutorial.smog.recovery.road_gone");
  }
}
