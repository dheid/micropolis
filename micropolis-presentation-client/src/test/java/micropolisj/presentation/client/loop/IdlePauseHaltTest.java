package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the listener for a halted simulation hears. */
class IdlePauseHaltTest {
  private final List<Boolean> halts = new ArrayList<>();
  private Speed speed = Speed.NORMAL;
  private final IdlePause idle =
      new IdlePause(
          new SuspendableScheduler(new FakeScheduler()),
          blinking -> {},
          () -> true,
          () -> speed,
          (shown, waiting) -> {},
          (running, visible) -> {});

  @BeforeEach
  void listen() {
    idle.setHaltListener(halts::add);
  }

  @Test
  void isNotHaltedWhileTheGameRuns() {
    idle.update();

    assertThat(halts).containsExactly(false);
  }

  @Test
  void isHaltedByThePauseOfThePlayer() {
    speed = Speed.PAUSED;

    idle.update();

    assertThat(halts).containsExactly(true);
  }

  @Test
  void isHaltedBehindAnotherWindow() {
    idle.setInForeground(false);

    assertThat(halts).containsExactly(true);
  }
}
