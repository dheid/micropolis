package micropolisj.presentation.client.loop;

import static com.google.common.base.Preconditions.checkArgument;

import micropolisj.gameplay.setting.Speed;

/**
 * How the loop ticks at a speed: every {@code periodMillis}, with {@code steps} steps of the
 * simulation each.
 */
record LoopTick(int periodMillis, int steps) {

  /**
   * Multiplies the period and the steps of {@code speed} by the smallest whole factor that makes
   * the period at least {@code minimumPeriodMillis}, so that the simulation runs as fast as before
   * but draws fewer frames.
   */
  static LoopTick forSpeed(Speed speed, int minimumPeriodMillis) {
    checkArgument(minimumPeriodMillis >= 0, "Negative minimum period: %s", minimumPeriodMillis);
    int delay = speed.getAnimationDelay();
    int factor = Math.max(1, (minimumPeriodMillis + delay - 1) / delay);
    return new LoopTick(delay * factor, speed.getSimStepsPerUpdate() * factor);
  }
}
