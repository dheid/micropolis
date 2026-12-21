package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PhotoPauseTest {
  private final PhotoMode mode = new PhotoMode();
  private final RecordingPause simulation = new RecordingPause();

  PhotoPauseTest() {
    new PhotoPause(mode, simulation);
  }

  @Test
  void doesNothingWhileTheModeIsOff() {
    assertThat(simulation.getEvents()).isEmpty();
  }

  @Test
  void haltsTheSimulationWhenTheModeComesOn() {
    mode.enter();

    assertThat(simulation.getEvents()).containsExactly(RecordingPause.PAUSED);
  }

  @Test
  void resumesTheSimulationWhenTheModeEnds() {
    mode.enter();

    mode.leave();

    assertThat(simulation.getEvents())
        .containsExactly(RecordingPause.PAUSED, RecordingPause.RESUMED);
  }

  @Test
  void haltsOnlyOnceWhileTheChoicesChange() {
    mode.enter();

    mode.getChoices().chooseScale(PhotoScale.TWO);

    assertThat(simulation.getEvents()).containsExactly(RecordingPause.PAUSED);
  }

  @Test
  void haltsAgainOnAnotherVisit() {
    mode.enter();
    mode.leave();

    mode.enter();

    assertThat(simulation.getEvents())
        .containsExactly(RecordingPause.PAUSED, RecordingPause.RESUMED, RecordingPause.PAUSED);
  }
}
