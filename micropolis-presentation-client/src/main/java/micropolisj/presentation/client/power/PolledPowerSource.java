package micropolisj.presentation.client.power;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.power.PowerState;
import micropolisj.foundation.timing.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A {@link PowerSource} for systems that are asked for their state, about once a minute and in the
 * background, because the answer may need a program of the system. While the scheduler is halted,
 * nothing is asked. The probe answers {@link PowerState#MAINS} if the system says nothing, the
 * background executor runs it and the user thread one runs on the user interface thread.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class PolledPowerSource implements PowerSource {
  private static final Logger LOG = LoggerFactory.getLogger(PolledPowerSource.class);

  // halted timers start anew when they go on, so a timer of a whole minute might never run for a
  // player who switches windows often; this one only looks at the clock
  private static final int TICK_MILLIS = 10_000;
  private static final Duration INTERVAL = Duration.ofMinutes(1);

  private final Supplier<PowerState> probe;
  private final InstantSource clock;
  private final Executor background;
  private final Executor userThread;
  private final Collection<Consumer<PowerState>> listeners = new ArrayList<>();
  private PowerState state = PowerState.MAINS;
  private Instant due = Instant.MIN;

  /** Asks the system now and from then on. */
  public void start(Scheduler timers) {
    askIfDue();
    timers.repeat(TICK_MILLIS, this::askIfDue);
  }

  @Override
  public PowerState getState() {
    return state;
  }

  @Override
  public void subscribe(Consumer<PowerState> listener) {
    listeners.add(listener);
  }

  private void askIfDue() {
    Instant now = clock.instant();
    if (!now.isBefore(due)) {
      due = now.plus(INTERVAL);
      background.execute(this::ask);
    }
  }

  private void ask() {
    PowerState answer = probe.get();
    userThread.execute(() -> take(answer));
  }

  private void take(PowerState answer) {
    if (!answer.equals(state)) {
      state = answer;
      LOG.info("Power state changed: {}", answer);
      listeners.forEach(listener -> listener.accept(answer));
    }
  }
}
