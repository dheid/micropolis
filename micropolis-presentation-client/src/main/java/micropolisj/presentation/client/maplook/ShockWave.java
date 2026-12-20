package micropolisj.presentation.client.maplook;

import java.time.Duration;

/** The ring that an explosion sends over the map: it races outward, slows down and fades. */
public final class ShockWave {
  private final long durationNanos;
  private final float maxRadius;
  private long startNanos;
  private boolean isStarted;

  public ShockWave(int durationMillis, float maxRadius) {
    this.durationNanos = Duration.ofMillis(durationMillis).toNanos();
    this.maxRadius = maxRadius;
  }

  /** Starts the wave, or starts it anew while it runs. */
  public void start(long nowNanos) {
    startNanos = nowNanos;
    isStarted = true;
  }

  public boolean isRunning(long nowNanos) {
    return isStarted && nowNanos - startNanos < durationNanos;
  }

  /** The radius of the ring, which grows fast at first and then slower, like a real blast. */
  public float radiusAt(long nowNanos) {
    float left = 1 - elapsedShare(nowNanos);
    return maxRadius * (1 - left * left);
  }

  /** From 1 at the start down to 0, and 0 while the wave does not run. */
  public float strengthAt(long nowNanos) {
    return isRunning(nowNanos) ? 1 - elapsedShare(nowNanos) : 0;
  }

  private float elapsedShare(long nowNanos) {
    return Math.clamp((float) (nowNanos - startNanos) / durationNanos, 0f, 1f);
  }
}
