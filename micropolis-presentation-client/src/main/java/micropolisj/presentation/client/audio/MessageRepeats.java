package micropolisj.presentation.client.audio;

import java.util.EnumMap;
import java.util.Map;
import micropolisj.gameplay.event.MicropolisMessage;

/**
 * Keeps the game from nagging: the same message is heard again only after the time its tone asks
 * for, counted in city time, and a warning steps back behind an emergency of the same week.
 */
final class MessageRepeats {
  private static final int NEVER = -1;

  private final Map<MicropolisMessage, Integer> heardAt = new EnumMap<>(MicropolisMessage.class);
  private int latest;
  private int urgentAt = NEVER;

  /** Whether the message may be heard now, which counts as hearing it. */
  boolean letsThrough(MicropolisMessage message, MessageSignal signal, int cityTime) {
    // an earlier moment of the city or another one, where nothing has been heard yet
    if (cityTime < latest) {
      forget();
    }
    latest = cityTime;
    Integer heard = heardAt.get(message);
    boolean outranked = signal == MessageSignal.WARNING && cityTime == urgentAt;
    if (outranked || (heard != null && cityTime - heard < signal.weeksApart())) {
      return false;
    }
    heardAt.put(message, cityTime);
    if (signal == MessageSignal.URGENT) {
      urgentAt = cityTime;
    }
    return true;
  }

  void forget() {
    heardAt.clear();
    latest = 0;
    urgentAt = NEVER;
  }
}
