package micropolisj.subsystem.audio;

import static micropolisj.subsystem.audio.FakeMusicDevice.happened;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import micropolisj.subsystem.audio.sample.Tones;
import org.junit.jupiter.api.Test;

/** When the player has to stay silent, and how it ends. */
class StreamingMusicOutputSilenceTest {

  private static final String TONE = "tone.mp3";

  private final RecordingMusicListener listener = new RecordingMusicListener();

  private static StreamingMusicOutput output(MusicDevice device) {
    return new StreamingMusicOutput(Runnable::run, device);
  }

  private static StreamingMusicOutput closed(MusicDevice device) {
    try (StreamingMusicOutput output = output(device)) {
      output.setVolume(0.5);
      return output;
    }
  }

  private void play(StreamingMusicOutput output, String file) {
    output.play(List.of(Tones.url(file)), Duration.ZERO, listener);
  }

  @Test
  void staysSilentWithoutADevice() throws InterruptedException {
    FakeMusicDevice device = FakeMusicDevice.missing();
    try (device;
        StreamingMusicOutput output = output(device)) {
      play(output, TONE);
      happened(device.getOpened());

      // without a device the piece is dropped instead of played into nothing
      assertThat(listener.getCalls().poll(500, TimeUnit.MILLISECONDS)).isNull();
    }
  }

  @Test
  void leavesTheDeviceAloneForABrokenFile() {
    FakeMusicDevice device = FakeMusicDevice.working();
    try (device;
        StreamingMusicOutput output = output(device)) {
      // closing waits for the thread, which opens the file first
      play(output, "tone-44100.mp3");
    }

    assertThat(device.getOpened().availablePermits()).isZero();
  }

  @Test
  void closingEndsTheThreadOfAPausedPiece() throws InterruptedException {
    FakeMusicDevice device = FakeMusicDevice.gated();
    try (device;
        StreamingMusicOutput output = output(device)) {
      play(output, TONE);
      happened(device.getWritten());
      output.pause(Duration.ZERO);
      device.getWrites().release(1000);
      happened(device.getHalted());
    }

    // the thread gives the line back as it ends, and close waits for that
    assertThat(device.getClosed().availablePermits()).isPositive();
  }

  @Test
  void doesNotCallAPieceThatAFadeOutDiscarded() throws InterruptedException {
    List<Runnable> waiting = new CopyOnWriteArrayList<>();
    FakeMusicDevice device = FakeMusicDevice.working();
    try (device;
        StreamingMusicOutput output = new StreamingMusicOutput(waiting::add, device)) {
      play(output, TONE);
      happened(device.getClosed());
      output.fadeOut(Duration.ofSeconds(1));
      waiting.forEach(Runnable::run);

      assertThat(listener.getCalls()).isEmpty();
    }
  }

  @Test
  void playsNothingAfterItWasClosed() throws InterruptedException {
    try (FakeMusicDevice device = FakeMusicDevice.working()) {
      play(closed(device), TONE);

      assertThat(device.getOpened().tryAcquire(200, TimeUnit.MILLISECONDS)).isFalse();
    }
  }

  @Test
  void refusesALevelBeyondTheRecordedOne() {
    try (FakeMusicDevice device = FakeMusicDevice.working();
        StreamingMusicOutput output = output(device)) {
      assertThatThrownBy(() -> output.setVolume(1.5)).isInstanceOf(IllegalArgumentException.class);
    }
  }
}
