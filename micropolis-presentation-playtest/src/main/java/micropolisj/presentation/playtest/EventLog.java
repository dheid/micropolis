package micropolisj.presentation.playtest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.playtest.answer.CityEvent;
import micropolisj.presentation.playtest.answer.DrainedEvents;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.gamescenario.Judgement;
import org.jspecify.annotations.Nullable;

/** Collects the messages of the city until the next answer reports them. */
final class EventLog implements CityListener {

  private static final int MAX_EVENTS = 10;

  /** Each event, without its count, with how often it happened. */
  private final Map<CityEvent, Integer> events = new LinkedHashMap<>();

  private static final int MAX_HISTORY = 30;

  /** The last messages of the city, for pictures of them. */
  private final Deque<MicropolisMessage> recent = new ArrayDeque<>();

  private final Set<StopReason> reasons = EnumSet.noneOf(StopReason.class);

  /** The verdict of the scenario, kept until another city is played. */
  @Getter(AccessLevel.PACKAGE)
  private @Nullable Judgement judgement;

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    CityEvent event =
        loc == null
            ? new CityEvent(message.name(), null, null, null)
            : new CityEvent(message.name(), loc.getX(), loc.getY(), null);
    events.merge(event, 1, Integer::sum);
    recent.add(message);
    if (recent.size() > MAX_HISTORY) {
      recent.remove();
    }
    reasons.add(StopReason.kindOf(message));
    if (message == MicropolisMessage.SCENARIO_WON) {
      judgement = Judgement.WON;
    } else if (message == MicropolisMessage.SCENARIO_LOST) {
      judgement = Judgement.LOST;
    }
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

  List<MicropolisMessage> history() {
    return List.copyOf(recent);
  }

  void forgetHistory() {
    recent.clear();
    judgement = null;
  }

  /** The first collected events, and forgets all of them. */
  DrainedEvents drain() {
    List<CityEvent> drained = new ArrayList<>();
    events.forEach((event, count) ->
        drained.add(new CityEvent(event.event(), event.x(), event.y(), count > 1 ? count : null)));
    events.clear();
    reasons.clear();
    if (drained.isEmpty()) {
      return new DrainedEvents(null, null);
    }
    return drained.size() <= MAX_EVENTS
        ? new DrainedEvents(drained, null)
        : new DrainedEvents(
            List.copyOf(drained.subList(0, MAX_EVENTS)), drained.size() - MAX_EVENTS);
  }
}
