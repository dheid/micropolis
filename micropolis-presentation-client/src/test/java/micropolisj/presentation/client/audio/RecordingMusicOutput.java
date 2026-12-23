package micropolisj.presentation.client.audio;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;

/** Notes what the music was told to do, without playing anything. */
final class RecordingMusicOutput implements MusicOutput {
  @Getter private final List<String> calls = new ArrayList<>();

  @Override
  public void play(List<URL> layers, Duration fadeIn, MusicListener listener) {
    calls.add("play");
  }

  @Override
  public void fadeOut(Duration length) {
    calls.add("fadeOut " + length);
  }

  @Override
  public void stop() {
    calls.add("stop");
  }

  @Override
  public void pause(Duration fade) {
    calls.add("pause");
  }

  @Override
  public void resume(Duration fade) {
    calls.add("resume");
  }

  @Override
  public void setVolume(double volume) {
    calls.add("volume " + Math.round(volume * 100));
  }

  @Override
  public void soften(double level, Duration fade) {
    calls.add("soften");
  }

  @Override
  public void dip(double level, Duration fade, Duration hold) {
    calls.add("dip");
  }

  @Override
  public void setLayerLevels(List<Double> levels, Duration fade) {
    calls.add("layers");
  }

  @Override
  public void close() {
    calls.add("close");
  }
}
