package micropolisj.presentation.client.ambience;

import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.AmbientLoop;
import micropolisj.foundation.audio.SoundPlacement;

/** Remembers what would be heard. */
@Getter
final class RecordingAmbienceOutput implements AmbienceOutput {
  /** The levels of the loops that play, by their names. */
  private final Map<String, Float> loops = new LinkedHashMap<>();

  /** The names of the single sounds that were played. */
  private final List<String> singles = new ArrayList<>();

  /** The names of the sounds that moved across. */
  private final List<String> passes = new ArrayList<>();

  private final List<SoundPlacement> passStarts = new ArrayList<>();
  private final List<Float> passEnds = new ArrayList<>();
  private final List<Float> passLevels = new ArrayList<>();
  private final List<SoundPlacement> placements = new ArrayList<>();
  private final List<Float> singleLevels = new ArrayList<>();
  private final List<Duration> fadeOuts = new ArrayList<>();
  private Duration lastFade = Duration.ZERO;
  private double volume = Double.NaN;
  private double softened = 1;

  @Override
  public void playLoops(List<AmbientLoop> wanted, Duration fade) {
    loops.clear();
    wanted.forEach(loop -> loops.put(nameOf(loop.file()), loop.level()));
    lastFade = fade;
  }

  @Override
  public void playOnce(URL file, float level, SoundPlacement placement) {
    singles.add(nameOf(file));
    singleLevels.add(level);
    placements.add(placement);
  }

  @Override
  public void playPassing(URL file, float level, SoundPlacement placement, float endPan) {
    passes.add(nameOf(file));
    passLevels.add(level);
    passStarts.add(placement);
    passEnds.add(endPan);
  }

  @Override
  public void setVolume(double newVolume) {
    volume = newVolume;
  }

  @Override
  public void soften(double level) {
    softened = level;
  }

  @Override
  public void fadeOut(Duration length) {
    loops.clear();
    fadeOuts.add(length);
  }

  private static String nameOf(URL file) {
    return file.getPath().replaceAll(".*/|\\.mp3$", "");
  }
}
