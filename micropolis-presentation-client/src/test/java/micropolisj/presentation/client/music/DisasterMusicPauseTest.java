package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

/** The time of a disaster stands still while the simulation does. */
class DisasterMusicPauseTest {
  private final DisasterStage stage = DisasterStage.playing();
  private final BackgroundMusic music = stage.getCity().getMusic();

  @Test
  void runsNoTimerWhileTheGameIsHalted() {
    stage.strike(Disaster.FIRE);

    music.hold(/* halted= */ true);

    assertThat(stage.timers()).isZero();
  }

  @Test
  void runsNoTimerForADisasterThatStrikesDuringThePause() {
    music.hold(/* halted= */ true);

    stage.strike(Disaster.FIRE);

    assertThat(stage.timers()).isZero();
  }

  @Test
  void doesNotCountThePause() {
    stage.strike(Disaster.FIRE);
    stage.pass(Duration.ofSeconds(20));
    music.hold(/* halted= */ true);
    stage.pass(Duration.ofHours(1));

    music.hold(/* halted= */ false);

    assertThat(stage.getCity().wake()).isEqualTo(Duration.ofSeconds(25));
  }

  @Test
  void countsNothingBeforeAPauseEndsInWhichTheDisasterStruck() {
    music.hold(/* halted= */ true);
    stage.strike(Disaster.FIRE);
    stage.pass(Duration.ofMinutes(1));

    music.hold(/* halted= */ false);

    assertThat(stage.getCity().wake()).isEqualTo(Duration.ofSeconds(45));
  }

  @Test
  void keepsItsTimerWhenItIsToldAgainThatTheGameRuns() {
    stage.strike(Disaster.FIRE);
    stage.pass(Duration.ofSeconds(20));

    music.hold(/* halted= */ false);

    assertThat(stage.getCity().getScheduler().getRequestedDelay()).isEqualTo(45_000);
  }

  @Test
  void endsTheTimerWhenTheGameIsClosed() {
    stage.strike(Disaster.FIRE);

    music.close();

    assertThat(stage.timers()).isZero();
  }
}
