package micropolisj.playtest;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import micropolisj.engine.CityListener;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** Collects the messages of the city until the next answer reports them. */
final class EventLog implements CityListener {
  private static final int SINGLE = 1;
  private final Map<String, Integer> events = new LinkedHashMap<>();
  private final Set<StopReason> reasons = EnumSet.noneOf(StopReason.class);

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    String event =
        loc == null ? message.name() : message.name() + "@" + loc.getX() + "," + loc.getY();
    events.merge(event, 1, Integer::sum);
    reasons.add(StopReason.kindOf(message));
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // nobody listens
  }

  @Override
  public void fundsChanged() {
    // every answer reports the funds
  }

  @Override
  public void optionsChanged() {
    // every status reports the options
  }

  /** The kind of one of the collected events that is among the wanted ones, or null. */
  @Nullable StopReason firstOf(Set<StopReason> wanted) {
    return reasons.stream().filter(wanted::contains).findFirst().orElse(null);
  }

  /** The collected events as text, starting with a space, and forgets them. */
  String drain() {
    StringBuilder text = new StringBuilder();
    events.forEach((event, count) -> {
      text.append(' ').append(event);
      if (count > SINGLE) {
        text.append('*').append(count);
      }
    });
    events.clear();
    reasons.clear();
    return text.isEmpty() ? "" : " events" + text;
  }
}
