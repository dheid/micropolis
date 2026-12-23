package micropolisj.presentation.client.notification;

import java.util.ResourceBundle;
import java.util.function.Supplier;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.text.LocalizedBundle;
import org.jspecify.annotations.Nullable;

/**
 * A line of the {@link MessageLog} as it was written: a city message, whose text and date are
 * formatted when the line is read, so that they follow the language, or a text that is shown as it
 * is.
 *
 * @param message the city message, or null for a text of another source
 * @param written the text of a line that is no city message, read when the line is read
 * @param count how often the line was added in a row
 * @param kind the sort of the message
 * @param cityTime the time of the city when it was added last, or {@link #NO_CITY_TIME}
 */
record MessageEntry(
    @Nullable MicropolisMessage message,
    Supplier<String> written,
    int count,
    MessageKind kind,
    int cityTime,
    @Nullable PlacedMessage place) {
  static final int NO_CITY_TIME = -1;

  private static final ResourceBundle CITY_MESSAGE_STRINGS =
      new LocalizedBundle("strings.CityMessages");

  String text(HousingWording housing) {
    return message == null
        ? written.get()
        : CITY_MESSAGE_STRINGS.getString(housing.keyFor(message.name()));
  }

  MessageLine line(HousingWording housing) {
    String date = cityTime == NO_CITY_TIME ? "" : GameFormats.date(cityTime);
    return new MessageLine(text(housing), count, kind, date, place);
  }

  /** This line, added at {@code time} after {@code repeats} equal ones. */
  MessageEntry addedAfter(int repeats, int time) {
    return new MessageEntry(message, written, repeats + 1, kind, time, place);
  }

  /** This line as the first of its kind, added at {@code time}. */
  MessageEntry addedAt(int time) {
    return new MessageEntry(message, written, 1, kind, time, place);
  }
}
