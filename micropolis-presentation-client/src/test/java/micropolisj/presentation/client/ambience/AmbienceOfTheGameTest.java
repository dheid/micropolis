package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.loop.IdlePause;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The ambience hears from the parts of the game whether it is watched and asks the player. */
class AmbienceOfTheGameTest {
  private final FakeScheduler scheduler = new FakeScheduler();
  private final RecordingAmbienceOutput output = new RecordingAmbienceOutput();
  private final City city = new City(new Random(1));
  private final IdlePause idle =
      new IdlePause(
          new SuspendableScheduler(new FakeScheduler()),
          blinking -> {},
          () -> true,
          () -> Speed.NORMAL,
          (speed, waiting) -> {},
          (running, visible) -> {});
  private final SimulationLoop loop =
      new SimulationLoop(
          new FakeScheduler(),
          city::getSimulation,
          city::getSettings,
          new SilentSimulationListener());

  @BeforeEach
  void play() {
    Ambience.forGame(
            output,
            scheduler,
            new MapView(120, 100, 16),
            idle,
            loop,
            () ->
                new AmbienceScene(
                    city.getMapSource(), GameMode.MODERN, MapLight.DAY, /* savingBattery= */ false))
        .apply(GameOptions.defaults());
    idle.update();
  }

  @Test
  void beginsWhenTheGameRunsInSight() {
    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void stopsWhenTheWindowIsMinimized() {
    idle.setMinimized(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void isSofterWhileThePlayerIsAsked() {
    loop.pausedUntil(CompletableFuture::new);

    assertThat(output.getSoftened()).isEqualTo(Ambience.UNDER_A_DIALOG);
  }
}
