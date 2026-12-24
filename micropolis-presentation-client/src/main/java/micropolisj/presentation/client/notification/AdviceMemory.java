package micropolisj.presentation.client.notification;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import micropolisj.gameplay.event.MicropolisMessage;

/**
 * Remembers the recurring advice about problems, which opens a notice only when the problem first
 * appears. The advisor repeats it every {@value #ADVICE_CYCLE_WEEKS} weeks while the problem lasts,
 * (a falling land value every year, which is sooner), so a longer silence means that the problem
 * had gone in between.
 */
final class AdviceMemory {
  static final int ADVICE_CYCLE_WEEKS = 64;

  private static final Set<MicropolisMessage> RECURRING =
      EnumSet.of(
          MicropolisMessage.HIGH_POLLUTION,
          MicropolisMessage.HIGH_CRIME,
          MicropolisMessage.CRIME_RISING,
          MicropolisMessage.POLLUTION_RISING,
          MicropolisMessage.FUNDS_RUNNING_LOW,
          MicropolisMessage.LAND_VALUE_DECLINING,
          MicropolisMessage.HIGH_TRAFFIC);

  private final Map<MicropolisMessage, Integer> lastSaid = new EnumMap<>(MicropolisMessage.class);

  /** Whether the message, said at {@code cityTime}, is news worth a notice. */
  boolean isNews(MicropolisMessage message, int cityTime) {
    if (!RECURRING.contains(message)) {
      return true;
    }
    Integer before = lastSaid.put(message, cityTime);
    return before == null || cityTime < before || cityTime - before > ADVICE_CYCLE_WEEKS;
  }

  /** Forgets everything, for another city. */
  void forget() {
    lastSaid.clear();
  }
}
