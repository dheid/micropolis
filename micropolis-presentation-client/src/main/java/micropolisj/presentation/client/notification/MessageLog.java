package micropolisj.presentation.client.notification;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * The messages to the player, oldest first, whatever draws them. A message that repeats the line
 * before it does not add a line; the line counts the repeats instead, so the player sees that
 * something happened again. Call it on the UI thread only, like the views that listen to it.
 */
public final class MessageLog {
  private static final ResourceBundle CITY_MESSAGE_STRINGS =
      new LocalizedBundle("strings.CityMessages");

  private final List<MessageLine> entries = new ArrayList<>();
  private final List<Runnable> listeners = new ArrayList<>();

  /** The lines, oldest first. */
  public List<MessageLine> lines() {
    return List.copyOf(entries);
  }

  /** Adds the text of a city message in the language of the player. */
  public void appendCityMessage(MicropolisMessage message) {
    append(CITY_MESSAGE_STRINGS.getString(message.name()));
  }

  /** Adds a line in the language of the player, or counts a repeat of the last line. */
  public void append(String text) {
    Preconditions.checkNotNull(text);
    int last = entries.size() - 1;
    if (last >= 0 && entries.get(last).text().equals(text)) {
      entries.set(last, new MessageLine(text, entries.get(last).count() + 1));
    } else {
      entries.add(new MessageLine(text, 1));
    }
    notifyListeners();
  }

  /** Removes all messages, for example when another city is played. */
  public void clear() {
    entries.clear();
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
