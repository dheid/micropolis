package micropolisj.presentation.client.hint;

import static micropolisj.presentation.client.hint.HintSite.buildHomes;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.tutorial.LessonMove;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import micropolisj.presentation.client.tutorial.lesson.MoneyLesson;
import micropolisj.presentation.client.tutorial.lesson.SmogLesson;
import org.junit.jupiter.api.Test;

/** The hints and the first lesson of the tutorial. */
class HintLessonTest {
  private static final String FIRST_LESSON = GettingStartedLesson.KEY;

  private final HintTown town = new HintTown();

  @Test
  void leavesToTheRunningLessonWhatItExplains() {
    town.startLesson(FIRST_LESSON);
    buildHomes(town.getCity());
    town.getCity().getBudget().setTotalFunds(0);

    town.census();

    assertThat(town.title()).isEmpty();
  }

  @Test
  void explainsWhatTheRunningLessonDoesNot() {
    town.startLesson(FIRST_LESSON);
    town.getHints().cityMessage(MicropolisMessage.BROWNOUTS_REPORT, null);

    town.census();

    assertThat(town.title()).isEqualTo("Power Grid Overloaded");
  }

  @Test
  void countsTheHintsOfAFinishedLessonAsRead() {
    town.startLesson(FIRST_LESSON);

    town.getTutorial().move(LessonMove.SKIP);

    assertThat(town.getSettings().getSeenHints())
        .containsExactlyInAnyOrder("NO_FUNDS", "UNPOWERED_ZONE", "ROADLESS_ZONE", "NO_DESTINATION");
  }

  @Test
  void keepsThemUnreadWhenThePlayerEndsTheLesson() {
    town.startLesson(FIRST_LESSON);

    town.getTutorial().stop();

    assertThat(town.getSettings().getSeenHints()).isEmpty();
  }

  @Test
  void countsTheHintAboutFundsAsReadAfterTheMoneyLesson() {
    town.startLesson(MoneyLesson.KEY);

    town.getTutorial().move(LessonMove.SKIP);

    assertThat(town.getSettings().getSeenHints()).containsExactly("NO_FUNDS");
  }

  @Test
  void countsTheHintAboutStationsAsReadAfterTheTrafficLesson() {
    town.startLesson(SmogLesson.KEY);

    town.getTutorial().move(LessonMove.SKIP);

    assertThat(town.getSettings().getSeenHints()).containsExactly("RAILS_WITHOUT_STATION");
  }
}
