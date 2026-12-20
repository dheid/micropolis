package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The lines of the log follow a change of the language, as far as they can be formatted anew. */
class MessageLogLanguageTest {
  private final Locale before = Locale.getDefault();
  private final MessageLog log = new MessageLog();

  @BeforeEach
  void startInEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  private static String german(MicropolisMessage message) {
    return ResourceBundle.getBundle("strings.CityMessages", Locale.GERMAN)
        .getString(message.name());
  }

  @Test
  void aCityMessageIsShownInTheNewLanguage() {
    log.appendCityMessage(MicropolisMessage.NEED_ROADS, null);

    Locale.setDefault(Locale.GERMAN);
    log.languageChanged();

    assertThat(log.lines().get(0).text()).isEqualTo(german(MicropolisMessage.NEED_ROADS));
  }

  @Test
  void aTextOfAnotherSourceStaysAsItWasWritten() {
    log.append("Secret found");

    Locale.setDefault(Locale.GERMAN);
    log.languageChanged();

    assertThat(log.lines().get(0).text()).isEqualTo("Secret found");
  }

  @Test
  void theCountOfRepeatsSurvivesTheSwitch() {
    log.appendCityMessage(MicropolisMessage.NEED_ROADS, null);
    log.appendCityMessage(MicropolisMessage.NEED_ROADS, null);

    Locale.setDefault(Locale.GERMAN);
    log.languageChanged();

    assertThat(log.lines().get(0).count()).isEqualTo(2);
  }

  @Test
  void theDateOfALineIsWrittenInTheNewLanguage() {
    log.startCity(() -> 0);
    log.append("A");

    Locale.setDefault(Locale.JAPANESE);
    log.languageChanged();

    assertThat(log.lines().get(0).date()).isEqualTo(GameFormats.date(0));
  }

  @Test
  void theViewsLearnOfTheChange() {
    AtomicInteger notified = new AtomicInteger();
    log.subscribe(notified::incrementAndGet);

    log.languageChanged();

    assertThat(notified).hasValue(1);
  }
}
