package micropolisj.presentation.client.music;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.Getter;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;

/** Notes what the music was told to do, without playing anything. */
final class RecordingMusicOutput implements MusicOutput {
  @Getter private final List<String> calls = new ArrayList<>();

  @Getter private final List<String> played = new ArrayList<>();
  @Getter private final List<Duration> fadeIns = new ArrayList<>();
  @Getter private MusicListener listener = new PieceReports(() -> {}, () -> {});

  @Override
  public void play(List<URL> layers, Duration fadeIn, MusicListener reports) {
    String file = layers.get(0).getPath();
    played.add(file.substring(file.lastIndexOf('/') + 1, file.length() - ".mp3".length()));
    fadeIns.add(fadeIn);
    listener = reports;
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
    calls.add("pause " + fade);
  }

  @Override
  public void resume(Duration fade) {
    calls.add("resume " + fade);
  }

  @Override
  public void setVolume(double volume) {
    calls.add("volume " + Math.round(volume * 100));
  }

  @Override
  public void soften(double level, Duration fade) {
    calls.add("soften " + level);
  }

  @Override
  public void dip(double level, Duration fade, Duration hold) {
    calls.add(String.format(Locale.ROOT, "dip %.3f %s %s", level, fade, hold));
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
