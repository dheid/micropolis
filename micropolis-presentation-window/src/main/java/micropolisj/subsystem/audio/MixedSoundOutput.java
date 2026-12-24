package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Getter;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.audio.SoundPlacement;

/**
 * Plays sounds, WAV and MP3 files, on the audio device of the computer. They are mixed here rather
 * than played as clips, because a clip buffers a second of sound, so that it cannot be faded out to
 * make room for a more important one.
 */
public final class MixedSoundOutput implements SoundOutput {
  private static final Logger LOG = System.getLogger(MixedSoundOutput.class.getName());

  // reading, decoding and resampling a file takes too long for the thread that asks for the sound
  private final Executor decoder;
  private final EffectPlayer player;

  /** The ambience, which plays on the same line, so that it shares the room of the effects. */
  @Getter private final AmbienceOutput ambience;

  // counts the calls of stopAll, so that a sound that was still being decoded stays silent
  private final AtomicInteger stops = new AtomicInteger();

  public MixedSoundOutput() {
    this(
        new CompletableFuture<>().defaultExecutor(),
        JavaSoundMusicDevice.forEffects(),
        task -> DaemonThread.start("micropolis-sounds", task));
  }

  MixedSoundOutput(Executor decoder, MusicDevice device, Executor thread) {
    this.decoder = decoder;
    player = new EffectPlayer(device, thread);
    ambience = new MixedAmbienceOutput(decoder, player);
  }

  @Override
  public void stopAll() {
    player.change(mixer -> {
      stops.incrementAndGet();
      mixer.fadeOutAll();
    });
  }

  @Override
  public void play(SoundCue cue) {
    if (cue.level() * cue.placement().level() <= 0) {
      return;
    }
    int asked = stops.get();
    decoder.execute(() -> decodeAndStart(cue, asked));
  }

  private void decodeAndStart(SoundCue cue, int asked) {
    URL file = cue.file();
    SoundPlacement placement = cue.placement();
    try {
      float[] samples = PlacedSound.decode(file, placement);
      player.change(mixer -> {
        if (asked == stops.get()) {
          mixer.add(samples, cue.family(), cue.level() * placement.level(), placement.pan());
        }
      });
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot play " + file, e);
    }
  }
}
