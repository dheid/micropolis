package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

/** The names the query card shows for the buildings only the modern mode tells apart. */
class ZoneExactNamesTest {
  private static List<String> names(Locale locale) {
    ResourceBundle bundle = ResourceBundle.getBundle("strings/StatusMessages", locale);
    return List.of("zone.28", "zone.29", "zone.30", "zone.31").stream()
        .map(bundle::getString)
        .toList();
  }

  @Test
  void namesThemInEnglish() {
    assertThat(names(Locale.ROOT)).containsExactly("Hospital", "Church", "Park", "Coal Smoke");
  }

  @Test
  void namesThemInGerman() {
    assertThat(names(Locale.GERMAN)).containsExactly("Krankenhaus", "Kirche", "Park", "Kohlerauch");
  }
}
