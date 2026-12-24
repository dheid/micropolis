package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;
import org.junit.jupiter.api.Test;

/** What the tutorial hears of the tools, without the window missing anything of them. */
class TutorialToolReportTest {
  private final ReportedEffects effects = new ReportedEffects();
  private final LessonTown town = new LessonTown();
  private final ToolFeedback reported = TutorialReports.following(effects, town.getTutorial());
  private final AtomicInteger looks = new AtomicInteger();

  private void startAStepThatCounts(PlayerAction awaited) {
    town.start(
        SampleLesson.only(
            new LessonStep(
                "count",
                null,
                city -> {
                  looks.incrementAndGet();
                  return city.hasDone(awaited);
                },
                List.of())));
  }

  @Test
  void looksAtTheCityAgainAfterTheToolsBuilt() {
    startAStepThatCounts(PlayerAction.MOVED_MAP);

    reported.built();

    assertThat(looks).hasValue(2);
  }

  @Test
  void hearsOfAQuestionAboutAnyPartOfAZone() {
    town.use(MicropolisTool.RESIDENTIAL, 3, 4, 3);
    startAStepThatCounts(PlayerAction.ASKED_ABOUT_ZONE);

    reported.queried(4, 5);

    assertThat(town.shown().completed()).isTrue();
  }

  @Test
  void doesNotCountAQuestionAboutBareLand() {
    town.use(MicropolisTool.RESIDENTIAL, 3, 4, 3);
    startAStepThatCounts(PlayerAction.ASKED_ABOUT_ZONE);

    reported.queried(5, 4);

    assertThat(town.shown().completed()).isFalse();
  }

  @Test
  void passesBuildingAndQueriesOn() {
    reported.built();
    reported.queried(3, 4);

    assertThat(effects.told()).containsExactly("built", "queried 3,4");
  }

  @Test
  void passesEverythingElseOn() {
    reported.confirmDemolition(new DemolitionWarning(0, /* undoable= */ true));
    reported.message(MicropolisMessage.INSUFFICIENT_FUNDS);
    reported.sound(Sound.BUILD, new CityLocation(1, 1));
    reported.applied(MicropolisTool.ROADS, new CityRect(1, 1, 1, 1));
    reported.builtWith(MicropolisTool.RAIL, new CityLocation(1, 1));
    reported.strokeGrew(new CityLocation(2, 1));
    reported.playerActed();

    assertThat(effects.told())
        .containsExactly(
            "asked",
            "message " + MicropolisMessage.INSUFFICIENT_FUNDS,
            "sound " + Sound.BUILD,
            "applied " + MicropolisTool.ROADS,
            "built with " + MicropolisTool.RAIL,
            "grew 2",
            "acted");
  }
}
