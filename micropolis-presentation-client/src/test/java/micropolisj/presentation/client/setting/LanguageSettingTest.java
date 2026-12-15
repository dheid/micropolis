package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Which locale the chosen language yields. */
class LanguageSettingTest {
  private static final String LANGUAGE = "language";

  private final FakePreferenceStore store = new FakePreferenceStore();

  private UserSettings reloaded(UserSettings settings) {
    settings.store();
    return new UserSettings(store);
  }

  @Test
  void doesNotFreezeTheSystemLanguage() {
    reloaded(new UserSettings(store));

    assertThat(store.get(LANGUAGE, "absent")).isEqualTo("absent");
  }

  @Test
  void keepsTheSystemCountryWhenNoLanguageWasChosen() {
    Locale swiss = Locale.forLanguageTag("de-CH");

    assertThat(new UserSettings(store).locale(swiss)).isEqualTo(swiss);
  }

  @Test
  void keepsTheSystemCountryWhenTheSystemLanguageWasChosen() {
    store.store(LANGUAGE, "de");
    Locale swiss = Locale.forLanguageTag("de-CH");

    assertThat(new UserSettings(store).locale(swiss)).isEqualTo(swiss);
  }

  @Test
  void usesTheChosenLanguage() {
    store.store(LANGUAGE, "sv");

    assertThat(new UserSettings(store).locale(Locale.US)).isEqualTo(Locale.forLanguageTag("sv"));
  }

  @Test
  void usesTheChosenRegionalVariant() {
    store.store(LANGUAGE, "pt-BR");

    assertThat(new UserSettings(store).locale(Locale.forLanguageTag("pt-PT")))
        .isEqualTo(Locale.forLanguageTag("pt-BR"));
  }

  @Test
  void keepsTheSystemLocaleOfTheChosenVariant() {
    store.store(LANGUAGE, "zh-CN");
    Locale system = Locale.forLanguageTag("zh-Hans-CN");

    assertThat(new UserSettings(store).locale(system)).isEqualTo(system);
  }
}
