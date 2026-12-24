package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.AmbientLoop;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.subsystem.audio.sample.LoopFile;
import micropolisj.subsystem.audio.sample.StereoAudio;

/**
 * Plays the ambience on the line of the effects. A loop is decoded once, when it is first wanted,
 * and repeated from memory until it is faded out.
 */
@RequiredArgsConstructor
final class MixedAmbienceOutput implements AmbienceOutput {
  private static final Logger LOG = System.getLogger(MixedAmbienceOutput.class.getName());

  private final Executor decoder;
  private final EffectPlayer player;

  // both are read and written only inside a change of the player, which guards them;
  // the files are keyed by their text, because comparing URLs may ask the network
  private final Map<String, Float> wanted = new HashMap<>();
  // being decoded, or not decodable, so that it is tried only once
  private final Set<String> claimed = new HashSet<>();

  // counts the calls of fadeOut, so that a sound that was still being decoded stays silent
  private final AtomicInteger stops = new AtomicInteger();

  @Override
  public void playLoops(List<AmbientLoop> loops, Duration fade) {
    if (player.isDeviceMissing()) {
      return;
    }
    int frames = StereoAudio.fadeFrames(fade);
    List<URL> undecoded = new ArrayList<>();
    player.change(mixer -> {
      wanted.clear();
      for (AmbientLoop loop : loops) {
        String name = loop.file().toExternalForm();
        wanted.put(name, loop.level());
        if (!mixer.getAmbience().isPlaying(name) && claimed.add(name)) {
          undecoded.add(loop.file());
        }
      }
      mixer.getAmbience().fadeLoops(wanted, frames);
    });
    undecoded.forEach(file -> decoder.execute(() -> decodeAndStart(file, frames)));
  }

  private void decodeAndStart(URL file, int frames) {
    String name = file.toExternalForm();
    try {
      short[] samples = LoopFile.decode(file);
      player.change(mixer -> {
        claimed.remove(name);
        if (wanted.containsKey(name)) {
          mixer.getAmbience().start(name, samples);
          mixer.getAmbience().fadeLoops(wanted, frames);
        }
      });
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot play " + file, e);
    }
  }

  @Override
  public void playOnce(URL file, float level, SoundPlacement placement) {
    playPassing(file, level, placement, placement.pan());
  }

  @Override
  public void playPassing(URL file, float level, SoundPlacement placement, float endPan) {
    if (level * placement.level() <= 0 || player.isDeviceMissing()) {
      return;
    }
    int asked = stops.get();
    decoder.execute(() -> decodeAndPlay(file, level, placement, endPan, asked));
  }

  private void decodeAndPlay(
      URL file, float level, SoundPlacement placement, float endPan, int asked) {
    try {
      float[] samples = PlacedSound.decode(file, placement);
      player.change(mixer -> {
        if (asked == stops.get()) {
          mixer
              .getAmbience()
              .playPassing(samples, level * placement.level(), placement.pan(), endPan);
        }
      });
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot play " + file, e);
    }
  }

  @Override
  public void setVolume(double volume) {
    MusicLevels.checkLevel(volume);
    player.change(mixer -> mixer.getAmbience().setVolume(volume));
  }

  @Override
  public void soften(double level) {
    MusicLevels.checkLevel(level);
    player.change(mixer -> mixer.getAmbience().setSoftened(level));
  }

  @Override
  public void fadeOut(Duration length) {
    player.change(mixer -> {
      stops.incrementAndGet();
      wanted.clear();
      mixer.getAmbience().fadeOut(StereoAudio.fadeFrames(length));
    });
  }
}
