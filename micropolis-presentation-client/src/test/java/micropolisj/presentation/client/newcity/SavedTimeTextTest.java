package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

final class SavedTimeTextTest {
  private static final Clock NOW =
      Clock.fixed(Instant.parse("2026-12-14T18:00:00Z"), ZoneOffset.UTC);

  private static String text(String saved) {
    ResourceBundle strings = ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);
    return new SavedTimeText(strings, Locale.UK, NOW).describe(Instant.parse(saved));
  }

  @Test
  void namesTheTimeOfAFileSavedToday() {
    assertThat(text("2026-12-14T14:32:00Z")).isEqualTo("Saved Today, 14:32");
  }

  @Test
  void namesTheTimeOfAFileSavedYesterday() {
    assertThat(text("2026-12-13T21:05:00Z")).isEqualTo("Saved Yesterday, 21:05");
  }

  @Test
  void namesTheDateOfAnOlderFile() {
    assertThat(text("2026-12-02T09:00:00Z")).isEqualTo("Saved 2 Dec 2026");
  }
}
