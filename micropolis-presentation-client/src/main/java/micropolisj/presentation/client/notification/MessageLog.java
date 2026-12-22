package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntSupplier;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.HousingWording;
import org.jspecify.annotations.Nullable;

/**
 * The messages to the player, oldest first, each with its kind and the date of the city, whatever
 * draws them. A message that repeats the line before it does not add a line; the line counts the
 * repeats instead, so the player sees that something happened again. The text of a city message and
 * the date are formatted when the lines are read, so they follow a change of the language. Call it
 * on the UI thread only, like the views that listen to it.
 */
public final class MessageLog {
  private static final String REPORT = "_REPORT";
  private static final Set<MicropolisMessage> DISASTERS =
      EnumSet.of(
          MicropolisMessage.FIRE_REPORT,
          MicropolisMessage.MONSTER_REPORT,
          MicropolisMessage.TORNADO_REPORT,
          MicropolisMessage.EARTHQUAKE_REPORT,
          MicropolisMessage.PLANECRASH_REPORT,
          MicropolisMessage.SHIPWRECK_REPORT,
          MicropolisMessage.TRAIN_CRASH_REPORT,
          MicropolisMessage.COPTER_CRASH_REPORT,
          MicropolisMessage.FIREBOMBING_REPORT,
          MicropolisMessage.EXPLOSION_REPORT,
          MicropolisMessage.FLOOD_REPORT,
          MicropolisMessage.MELTDOWN_REPORT,
          MicropolisMessage.RIOTING_REPORT);

  private final List<MessageEntry> entries = new ArrayList<>();
  private final List<Runnable> listeners = new ArrayList<>();
  private IntSupplier cityTime = () -> MessageEntry.NO_CITY_TIME;
  private final HousingWording housing;

  /** Whether new messages are written; the lines that are there stay. */
  @Setter private boolean written = true;

  /** A log that calls the housing problem a matter of costs. */
  public MessageLog() {
    this(HousingWording.costs());
  }

  public MessageLog(HousingWording housing) {
    this.housing = checkNotNull(housing);
  }

  /** The lines, oldest first. */
  public List<MessageLine> lines() {
    return entries.stream().map(entry -> entry.line(housing)).toList();
  }

  /** Adds a city message, which is shown in the language of the player at any time. */
  public void appendCityMessage(MicropolisMessage message, @Nullable CityLocation location) {
    PlacedMessage place = location == null ? null : new PlacedMessage(message, location);
    add(new MessageEntry(message, "", 1, kindOf(message), MessageEntry.NO_CITY_TIME, place));
  }

  /** Adds a line as it is, or counts a repeat of the last line. */
  public void append(String text) {
    checkNotNull(text);
    add(new MessageEntry(null, text, 1, MessageKind.ADVICE, MessageEntry.NO_CITY_TIME, null));
  }

  private void add(MessageEntry entry) {
    if (!written) {
      return;
    }
    int time = cityTime.getAsInt();
    int last = entries.size() - 1;
    if (last >= 0 && entries.get(last).text(housing).equals(entry.text(housing))) {
      entries.set(last, entry.addedAfter(entries.get(last).count(), time));
    } else {
      entries.add(entry.addedAt(time));
    }
    notifyListeners();
  }

  /** Removes all messages and dates the next ones with {@code cityTime}, for another city. */
  public void startCity(IntSupplier cityTime) {
    this.cityTime = cityTime;
    clear();
  }

  /** Removes all messages, for example when another city is played. */
  public void clear() {
    entries.clear();
    notifyListeners();
  }

  /** Tells the views that the language or the rules changed, so that they read the lines again. */
  public void textsChanged() {
    notifyListeners();
  }

  /** Has {@code listener} called whenever the log changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  // reports of disasters are alerts even where the original shows no notification for them
  private static MessageKind kindOf(MicropolisMessage message) {
    if (NotificationModel.kindOf(message) == NoticeKind.MILESTONE) {
      return MessageKind.MILESTONE;
    }
    if (DISASTERS.contains(message)) {
      return MessageKind.DISASTER;
    }
    boolean alert = message.isUseNotificationPane() || message.name().endsWith(REPORT);
    return alert ? MessageKind.ALERT : MessageKind.ADVICE;
  }

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
