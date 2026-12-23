package micropolisj.presentation.client.notification;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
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
    add(
        new MessageEntry(
            message,
            () -> "",
            1,
            MessageKind.ofMessage(message),
            MessageEntry.NO_CITY_TIME,
            place));
  }

  /** Adds a line as it is, or counts a repeat of the last line. */
  public void append(String text) {
    checkNotNull(text);
    add(new MessageEntry(null, () -> text, 1, MessageKind.ADVICE, MessageEntry.NO_CITY_TIME, null));
  }

  /**
   * Adds the explanation of a hint, in place of the last line of the message it explains, so that
   * the same is not said twice.
   *
   * @param raisedBy the message the hint explains, or null if it has none
   * @param explanation the text, also read anew when the language changed
   * @param place where to jump to from the line, or null if it has no place
   */
  public void explain(
      @Nullable MicropolisMessage raisedBy,
      Supplier<String> explanation,
      @Nullable PlacedMessage place) {
    MessageKind kind = MessageKind.ADVICE;
    if (written && raisedBy != null) {
      kind = MessageKind.ofMessage(raisedBy);
      int raising = entries.stream().map(MessageEntry::message).toList().lastIndexOf(raisedBy);
      if (raising >= 0) {
        entries.remove(raising);
      }
    }
    add(new MessageEntry(null, explanation, 1, kind, MessageEntry.NO_CITY_TIME, place));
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

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
