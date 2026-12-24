package micropolisj.subsystem.audio;

import static micropolisj.subsystem.audio.FakeMusicDevice.happened;
import static micropolisj.subsystem.audio.RecordingMusicListener.ENDING_SOON_CALL;
import static micropolisj.subsystem.audio.RecordingMusicListener.END_CALL;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import micropolisj.subsystem.audio.sample.Tones;
import org.junit.jupiter.api.Test;

class StreamingMusicOutputTest {

  private static final String TONE = "tone.mp3";

  private final RecordingMusicListener listener = new RecordingMusicListener();

  private static StreamingMusicOutput output(MusicDevice device) {
    return new StreamingMusicOutput(Runnable::run, device);
  }

  private void play(StreamingMusicOutput output, String file) {
    output.play(List.of(Tones.url(file)), Duration.ZERO, listener);
  }

  @Test
  void reportsTheComingEndAndThenTheEnd() throws InterruptedException {
    try (StreamingMusicOutput output = output(FakeMusicDevice.working())) {
      play(output, TONE);

      assertThat(List.of(listener.awaitCall(), listener.awaitCall()))
          .containsExactly(ENDING_SOON_CALL, END_CALL);
    }
  }

  @Test
  void closesTheLineOfTheDeviceWhenThePieceIsOver() throws InterruptedException {
    FakeMusicDevice device = FakeMusicDevice.working();
    try (device;
        StreamingMusicOutput output = output(device)) {
      play(output, TONE);

      assertThat(happened(device.getClosed())).isTrue();
    }
  }

  @Test
  void opensTheDeviceOffTheThreadOfTheCaller() throws InterruptedException {
    FakeMusicDevice device = FakeMusicDevice.working();
    try (device;
        StreamingMusicOutput output = output(device)) {
      play(output, TONE);
      happened(device.getClosed());

      assertThat(device.getOpenedByCaller().availablePermits()).isZero();
    }
  }
}
