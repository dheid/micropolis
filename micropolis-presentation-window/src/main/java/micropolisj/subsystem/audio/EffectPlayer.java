package micropolisj.subsystem.audio;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.subsystem.audio.sample.StereoAudio;

/**
 * Plays what the mixer adds up on one line of the device, as long as there is anything to hear, and
 * guards the mixer against the threads that change it.
 */
@RequiredArgsConstructor
final class EffectPlayer {
  private static final int BLOCK_FRAMES = StereoAudio.frames(Duration.ofMillis(10));

  private final MusicDevice device;
  // writes to the device as long as a sound plays
  private final Executor thread;

  private final EffectMixer mixer = new EffectMixer();
  // guards the mixer, whether it is being played and whether a device was found
  private final Lock lock = new ReentrantLock();
  private boolean running;
  private boolean deviceMissing;

  /**
   * Whether no device was found the last time, so that it is pointless to decode what nobody asked
   * for. The next effect of the game looks again.
   */
  boolean isDeviceMissing() {
    lock.lock();
    try {
      return deviceMissing;
    } finally {
      lock.unlock();
    }
  }

  /** Changes what is mixed, and starts the mixer if there is something to hear now. */
  void change(Consumer<EffectMixer> change) {
    if (changeAndCheckStart(change)) {
      thread.execute(this::playToTheEnd);
    }
  }

  private boolean changeAndCheckStart(Consumer<EffectMixer> change) {
    lock.lock();
    try {
      change.accept(mixer);
      boolean starts = !running && !mixer.isEmpty();
      running |= starts;
      return starts;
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
      deviceMissing = !open;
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
