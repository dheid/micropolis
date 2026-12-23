package micropolisj.subsystem.audio;

import java.io.IOException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import lombok.Getter;

/** An audio device in memory, with one line. */
final class FakeMusicDevice implements MusicDevice, MusicLine {

  /** Set on the thread of a test, so that the device can tell it from any other. */
  private final ThreadLocal<Boolean> onCaller = ThreadLocal.withInitial(() -> false);

  /** Each write takes a permit, so that a test decides how far the music gets. */
  @Getter private final Semaphore writes;

  @Getter private final Semaphore opened = new Semaphore(0);
  @Getter private final Semaphore written = new Semaphore(0);
  @Getter private final Semaphore halted = new Semaphore(0);
  @Getter private final Semaphore closed = new Semaphore(0);
  @Getter private final Semaphore openedByCaller = new Semaphore(0);

  private final boolean unavailable;

  private FakeMusicDevice(int permits, boolean unavailable) {
    this.writes = new Semaphore(permits);
    this.unavailable = unavailable;
    onCaller.set(true);
  }

  static FakeMusicDevice working() {
    return new FakeMusicDevice(Integer.MAX_VALUE, /* unavailable= */ false);
  }

  static FakeMusicDevice gated() {
    return new FakeMusicDevice(0, /* unavailable= */ false);
  }

  static FakeMusicDevice missing() {
    return new FakeMusicDevice(0, /* unavailable= */ true);
  }

  /** Waits for the event, and returns whether it happened at all. */
  static boolean happened(Semaphore event) throws InterruptedException {
    return event.tryAcquire(5, TimeUnit.SECONDS);
  }

  @Override
  public MusicLine open() throws IOException {
    if (onCaller.get()) {
      openedByCaller.release();
    }
    opened.release();
    if (unavailable) {
      throw new IOException("no device");
    }
    return this;
  }

  @Override
  public void write(float... samples) {
    written.release();
    writes.acquireUninterruptibly();
  }

  @Override
  public void halt() {
    halted.release();
  }

  @Override
  public void close() {
    closed.release();
  }
}
