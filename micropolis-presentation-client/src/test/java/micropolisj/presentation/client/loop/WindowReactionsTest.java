package micropolisj.presentation.client.loop;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class WindowReactionsTest {
  private final List<String> done = new ArrayList<>();
  private final FakeScheduler scheduler = new FakeScheduler();
  private final SuspendableScheduler simulation = new SuspendableScheduler(scheduler);
  private final IdlePause idle =
      new IdlePause(
          simulation,
          blinking -> {},
          () -> true,
          () -> Speed.NORMAL,
          (s, w) -> {},
          (running, visible) -> {});

  private WindowReactions discarding(boolean discard) {
    return new WindowReactions(
        () -> done.add("start"),
        () -> completedStage(discard),
        () -> done.add("close"),
        () -> done.add("deactivated"),
        () -> done.add("moved"),
        idle);
  }

  @Test
  void startsTheGameOnceTheWindowShows() {
    discarding(true).shown();

    assertThat(done).containsExactly("start");
  }

  @Test
  void closesTheWindowWhenTheCityMayGo() {
    discarding(true).closeRequested();

    assertThat(done).containsExactly("close");
  }

  @Test
  void keepsTheWindowOpenWhenThePlayerKeepsTheCity() {
    discarding(false).closeRequested();

    assertThat(done).isEmpty();
  }

  @Test
  void letsGoWhenAnotherWindowBecomesActive() {
    discarding(true).activeChanged(false);

    assertThat(done).containsExactly("deactivated");
  }

  @Test
  void keepsEverythingWhenTheWindowBecomesActive() {
    discarding(true).activeChanged(true);

    assertThat(done).isEmpty();
  }

  @Test
  void followsTheBoundsOfTheWindow() {
    discarding(true).boundsChanged();

    assertThat(done).containsExactly("moved");
  }

  @Test
  void haltsTheSimulationWhileMinimized() {
    simulation.repeat(1, () -> {});

    discarding(true).minimizedChanged(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void haltsTheSimulationWhileAnotherApplicationIsInFront() {
    simulation.repeat(1, () -> {});

    discarding(true).foregroundChanged(false);

    assertThat(scheduler.activeTasks()).isZero();
  }
}
