package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** What the views of the tutorial hear. */
class TutorialListenersTest {
  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();
  private final AtomicInteger calls = new AtomicInteger();

  @Test
  void tellsTheViewsAboutACompletedStep() {
    town.start(SampleLesson.WHOLE);
    tutorial.subscribe(calls::incrementAndGet);

    tutorial.playerDid(PlayerAction.MOVED_MAP);

    assertThat(calls).hasValue(1);
  }

  @Test
  void isSilentWhileTheStepStaysTheSame() {
    town.start(SampleLesson.WHOLE);
    tutorial.subscribe(calls::incrementAndGet);

    town.buildPlant();
    tutorial.playerDid(PlayerAction.MOVED_MAP);

    assertThat(calls).hasValue(1);
  }

  @Test
  void isSilentForAViewThatLeft() {
    Runnable undo = tutorial.subscribe(calls::incrementAndGet);
    tutorial.subscribe(calls::incrementAndGet);
    undo.run();

    town.start(SampleLesson.WHOLE);

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsTheViewsThatTheEndWasRead() {
    town.start(SampleLesson.WHOLE);
    tutorial.stop();
    tutorial.subscribe(calls::incrementAndGet);

    tutorial.closeEnd();

    assertThat(calls).hasValue(1);
  }

  @Test
  void stopsTheRunningLessonBeforeAnotherOneStarts() {
    town.start(SampleLesson.WHOLE);
    List<Optional<EndReason>> ends = new ArrayList<>();
    tutorial.subscribe(() -> ends.add(tutorial.getEnd().map(TutorialEnd::reason)));

    town.start(SampleLesson.WHOLE);

    assertThat(ends).containsExactly(Optional.of(EndReason.STOPPED), Optional.empty());
  }
}
