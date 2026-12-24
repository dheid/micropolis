package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The music goes down below a musical signal, by 8 dB, and is left alone otherwise. */
class MusicBelowSignalTest {
  private static final Duration SIGNAL = Duration.ofMillis(2_500);
  private static final String DIP = "dip 0.398 PT0.5S PT2.5S";

  private final MusicStage stage = new MusicStage("village-day", "disaster-fire");

  @BeforeEach
  void playMusic() {
    stage.play();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);
    stage.getOutput().getCalls().clear();
  }

  private List<String> calls() {
    return stage.getOutput().getCalls();
  }

  @Test
  void goesDownForTheSignalAndIsNeitherStoppedNorChanged() {
    stage.getMusic().makeRoomFor(SIGNAL);

    assertThat(calls()).containsExactly(DIP);
  }

  @Test
  void goesDownBelowTheSignalWhileADisasterHasTheMusic() {
    stage.getMusic().received(MicropolisMessage.FIRE_REPORT);

    stage.getMusic().makeRoomFor(SIGNAL);

    assertThat(calls()).endsWith("play", DIP);
  }

  // a lost scenario pauses the city and asks what to play next, while its signal is heard
  @Test
  void aPauseDuringTheSignalLeavesTheDipToItself() {
    stage.getMusic().makeRoomFor(SIGNAL);

    stage.getMusic().follow(/* paused= */ true, /* waitingOutOfSight= */ false);

    assertThat(calls()).containsExactly(DIP, "soften 0.5");
  }
}
