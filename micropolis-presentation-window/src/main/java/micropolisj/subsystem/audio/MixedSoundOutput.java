package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.subsystem.audio.sample.LowPass;
import micropolisj.subsystem.audio.sample.Mp3Effect;
import micropolisj.subsystem.audio.sample.StereoAudio;
import micropolisj.subsystem.audio.sample.WaveEffect;

/**
 * Plays sounds, WAV and MP3 files, on the audio device of the computer. They are mixed here rather
 * than played as clips, because a clip buffers a second of sound, so that it cannot be faded out to
 * make room for a more important one.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class MixedSoundOutput implements SoundOutput {
  private static final Logger LOG = System.getLogger(MixedSoundOutput.class.getName());
  private static final int BLOCK_FRAMES = StereoAudio.frames(Duration.ofMillis(10));

  // reading, decoding and resampling a file takes too long for the thread that asks for the sound
  private final Executor decoder;
  private final MusicDevice device;
  // writes to the device as long as a sound plays
  private final Executor player;

  private final EffectMixer mixer = new EffectMixer();
  // guards the mixer and whether it is being played
  private final Lock lock = new ReentrantLock();
  private boolean running;
  // counts the calls of stopAll, so that a sound that was still being decoded stays silent
  private final AtomicInteger stops = new AtomicInteger();

  public MixedSoundOutput() {
    this(
        new CompletableFuture<>().defaultExecutor(),
        JavaSoundMusicDevice.forEffects(),
        task -> DaemonThread.start("micropolis-sounds", task));
  }

  @Override
  public void stopAll() {
    lock.lock();
    try {
      stops.incrementAndGet();
      mixer.fadeOutAll();
    } finally {
      lock.unlock();
    }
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
    try {
      float[] samples =
          file.getPath().endsWith(".mp3") ? Mp3Effect.decode(file) : WaveEffect.decode(file);
      LowPass.dull(cue.placement().highs(), samples);
      if (add(samples, cue, asked)) {
        player.execute(this::playToTheEnd);
      }
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot play " + file, e);
    }
  }

  /** Hands the sound to the mixer and returns whether the mixer has to be started. */
  private boolean add(float[] samples, SoundCue cue, int asked) {
    lock.lock();
    try {
      if (asked != stops.get()) {
        return false;
      }
      SoundPlacement placement = cue.placement();
      mixer.add(samples, cue.family(), cue.level() * placement.level(), placement.pan());
      boolean idle = !running;
      running = true;
      return idle;
    } finally {
      lock.unlock();
    }
  }

  private void playToTheEnd() {
    float[] block = new float[BLOCK_FRAMES * StereoAudio.CHANNELS];
    boolean ended = false;
    try (DeviceLine line = new DeviceLine(device)) {
      boolean open = line.open();
      while (mixNext(open, block)) {
        line.write(block);
      }
      ended = true;
    } finally {
      // lets the next sound start anew if this thread ends by a failure
      if (!ended) {
        abandon();
      }
    }
  }

  /** Mixes the next block, or retires when no sound is left or there is no device for them. */
  private boolean mixNext(boolean open, float... block) {
    lock.lock();
    try {
      if (!open) {
        mixer.clear();
      }
      running = !mixer.isEmpty();
      if (running) {
        mixer.mix(block);
      }
      return running;
    } finally {
      lock.unlock();
    }
  }

  private void abandon() {
    lock.lock();
    try {
      mixer.clear();
      running = false;
    } finally {
      lock.unlock();
    }
  }
}
