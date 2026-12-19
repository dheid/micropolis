package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The views that show texts are refreshed when, and only when, the language changed. */
class ShownLanguageTest {
  private final Locale before = Locale.getDefault();
  private final List<String> events = new ArrayList<>();
  private ShownLanguage language;

  @BeforeEach
  void startInEnglish() {
    Locale.setDefault(Locale.ENGLISH);
    language =
        new ShownLanguage(
            locale -> events.add("show " + locale.getLanguage()),
            List.of(() -> events.add("first"), () -> events.add("second")));
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  @Test
  void doesNothingWhileTheLanguageStays() {
    language.update();

    assertThat(events).isEmpty();
  }

  @Test
  void showsTheNewLocaleBeforeTheViewsRefresh() {
    Locale.setDefault(Locale.GERMAN);

    language.update();

    assertThat(events).containsExactly("show de", "first", "second");
  }

  @Test
  void refreshesOnlyOncePerChange() {
    Locale.setDefault(Locale.GERMAN);
    language.update();
    events.clear();

    language.update();

    assertThat(events).isEmpty();
  }
}
