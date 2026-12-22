package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class OutageNoticeTest {
  private final Locale before = Locale.getDefault();

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  private static String leadIn(Locale locale) {
    Locale.setDefault(locale);
    return NotificationModel.ofPowerOutage(null, 1234).lead();
  }

  @Test
  void groupsTheDigitsAsEnglishDoes() {
    assertThat(leadIn(Locale.ENGLISH)).startsWith("1,234 zones");
  }

  @Test
  void groupsTheDigitsAsGermanDoes() {
    assertThat(leadIn(Locale.GERMAN)).startsWith("1.234 Zonen");
  }
}
