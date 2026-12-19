package micropolisj.presentation.client.newcity;

import java.text.MessageFormat;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/**
 * When a city file was saved, as the "new city" window shows it: the time for today and yesterday,
 * the date for older files, in the format of the player's {@code locale}, in the time zone of the
 * {@code clock}.
 */
@RequiredArgsConstructor
public final class SavedTimeText {
  private final ResourceBundle strings;
  private final Locale locale;
  private final Clock clock;

  /** The text for a file saved at {@code saved}. */
  public String describe(Instant saved) {
    ZonedDateTime time = saved.atZone(clock.getZone());
    LocalDate today = LocalDate.now(clock);
    String when;
    if (time.toLocalDate().equals(today)) {
      when = format("welcome.saved_today", clockTime(time));
    } else if (time.toLocalDate().equals(today.minusDays(1))) {
      when = format("welcome.saved_yesterday", clockTime(time));
    } else {
      when = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(time);
    }
    return format("welcome.saved", when);
  }

  private String clockTime(ZonedDateTime time) {
    return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(time);
  }

  private String format(String key, String value) {
    return new MessageFormat(strings.getString(key), locale).format(new Object[] {value});
  }
}
