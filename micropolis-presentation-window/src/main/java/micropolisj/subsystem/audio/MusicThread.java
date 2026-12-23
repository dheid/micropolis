package micropolisj.subsystem.audio;

import com.google.common.util.concurrent.Uninterruptibles;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Runs the mixer on a thread of its own, which writes to the device while pieces play and ends with
 * the last one. Changes to the mixer are handed over to that thread.
 */
@RequiredArgsConstructor
final class MusicThread implements AutoCloseable {
  private static final Logger LOG = System.getLogger(MusicThread.class.getName());

  /** How much is mixed at a time: the delay until a change is written to the line. */
  private static final int BLOCK_FRAMES = StereoAudio.frames(Duration.ofMillis(10));

  private static final Duration CLOSING = Duration.ofSeconds(1);

  private final MusicDevice device;
  private final MusicMixer mixer = new MusicMixer();
  private final BlockingQueue<Consumer<MusicMixer>> changes = new LinkedBlockingQueue<>();
  private final Lock lock = new ReentrantLock();

  /** Counts down when the running thread ends; {@code null} while none runs. */
  private @Nullable CountDownLatch running;

  private boolean closed;

  /** Makes a change on the music thread, which is started if none runs. */
  void run(Consumer<MusicMixer> change) {
    lock.lock();
    try {
      if (closed) {
        return;
      }
      changes.add(change);
      if (running == null) {
        CountDownLatch end = new CountDownLatch(1);
        running = end;
        start(() -> playToTheEnd(end));
      }
    } finally {
      lock.unlock();
    }
  }

  /** Makes a change that needs no thread of its own, at once if nothing plays. */
  void apply(Consumer<MusicMixer> change) {
    lock.lock();
    try {
      if (closed) {
        return;
      }
      if (running == null) {
        change.accept(mixer);
        mixer.settle();
      } else {
        changes.add(change);
      }
    } finally {
      lock.unlock();
    }
  }

  // writing to an audio line blocks; a daemon, so that it never keeps the game running
  @SuppressWarnings("PMD.DoNotUseThreads") // a rule for web servers; sound must stay off the UI
  private static void start(Runnable task) {
    Thread.ofPlatform().name("micropolis-music").daemon().start(task);
  }

  private void playToTheEnd(CountDownLatch end) {
    float[] block = new float[BLOCK_FRAMES * StereoAudio.CHANNELS];
    try (DeviceLine line = new DeviceLine(device)) {
      boolean more = true;
      while (more) {
        more = goesOn(line, block);
      }
    } finally {
      abandon(end);
      end.countDown();
    }
  }

  /** Takes the changes over and plays one block; returns whether there is more to do. */
  private boolean goesOn(DeviceLine line, float... block) {
    for (Consumer<MusicMixer> change = changes.poll(); change != null; change = changes.poll()) {
      change.accept(mixer);
    }
    if (mixer.isEmpty()) {
      return !retires();
    }
    if (mixer.isHeld()) {
      line.halt();
      // sleeps until the caller changes something
      Uninterruptibles.takeUninterruptibly(changes).accept(mixer);
    } else if (line.open()) {
      mixer.mix(block);
      line.write(block);
    } else {
      mixer.close();
    }
    return true;
  }

  private boolean retires() {
    lock.lock();
    try {
      boolean idle = changes.isEmpty();
      if (idle) {
        running = null;
      }
      return idle;
    } finally {
      lock.unlock();
    }
  }

  /** Lets the next change start a new thread if this one ends by a failure. */
  private void abandon(CountDownLatch end) {
    lock.lock();
    try {
      if (end.equals(running)) {
        mixer.close();
        running = null;
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void close() {
    CountDownLatch end;
    lock.lock();
    try {
      closed = true;
      end = running;
      if (end != null) {
        changes.add(playing -> playing.fadeOut(Duration.ZERO));
      }
    } finally {
      lock.unlock();
    }
    if (end != null && !Uninterruptibles.awaitUninterruptibly(end, CLOSING)) {
      LOG.log(Level.WARNING, "The music thread did not end");
    }
  }
}
