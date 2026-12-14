package micropolisj.gui.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import micropolisj.gui.platform.InterfaceTheme;
import micropolisj.gui.render.InterpolationMode;
import org.junit.jupiter.api.Test;

class UserSettingsTest {

  private static final GameOptions CUSTOM =
      new GameOptions(
          false,
          2,
          "de",
          24,
          InterpolationMode.NEAREST_NEIGHBOR,
          true,
          150,
          false,
          InterfaceTheme.HIGH_CONTRAST,
          WheelMode.PAN);

  private final FakePreferenceStore store = new FakePreferenceStore();

  private UserSettings reloaded(UserSettings settings) {
    settings.store();
    return new UserSettings(store);
  }

  @Test
  void emptyStoreYieldsDefaultOptions() {
    assertThat(new UserSettings(store).getOptions()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void optionsSurviveRestart() {
    UserSettings settings = new UserSettings(store);

    settings.setOptions(CUSTOM);

    assertThat(reloaded(settings).getOptions()).isEqualTo(CUSTOM);
  }

  @Test
  void anUnknownThemeInTheStoreYieldsTheLightTheme() {
    store.put("theme", "PINK");

    assertThat(new UserSettings(store).getOptions().theme()).isEqualTo(InterfaceTheme.LIGHT);
  }

  @Test
  void windowBoundsSurviveRestart() {
    UserSettings settings = new UserSettings(store);

    settings.setWindowBounds(new WindowBounds(10, 20, 800, 600, false));

    assertThat(reloaded(settings).getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 800, 600, false));
  }

  @Test
  void keepsSoundDisabledByAnEarlierVersion() {
    store.putBoolean("enable_sounds", false);

    assertThat(new UserSettings(store).getOptions().sound()).isFalse();
  }

  @Test
  void doesNotFreezeTheSystemLanguage() {
    reloaded(new UserSettings(store));

    assertThat(store.get("language", "absent")).isEqualTo("absent");
  }

  @Test
  void keepsTheSystemCountryWhenNoLanguageWasChosen() {
    Locale swiss = Locale.of("de", "CH");

    assertThat(new UserSettings(store).locale(swiss)).isEqualTo(swiss);
  }

  @Test
  void keepsTheSystemCountryWhenTheSystemLanguageWasChosen() {
    store.put("language", "de");
    Locale swiss = Locale.of("de", "CH");

    assertThat(new UserSettings(store).locale(swiss)).isEqualTo(swiss);
  }

  @Test
  void usesTheChosenLanguage() {
    store.put("language", "sv");

    assertThat(new UserSettings(store).locale(Locale.US)).isEqualTo(Locale.of("sv"));
  }

  @Test
  void usesTheChosenRegionalVariant() {
    store.put("language", "pt-BR");

    assertThat(new UserSettings(store).locale(Locale.of("pt", "PT")))
        .isEqualTo(Locale.of("pt", "BR"));
  }

  @Test
  void keepsTheSystemLocaleOfTheChosenVariant() {
    store.put("language", "zh-CN");
    Locale system = Locale.forLanguageTag("zh-Hans-CN");

    assertThat(new UserSettings(store).locale(system)).isEqualTo(system);
  }

  @Test
  void snapsStoredZoomToASupportedSize() {
    store.putInt("zoom", 1000);

    assertThat(new UserSettings(store).getOptions().zoom()).isEqualTo(32);
  }

  @Test
  void clampsStoredDifficulty() {
    store.putInt("difficulty", 9);

    assertThat(new UserSettings(store).getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void fallsBackToDefaultForAnUnknownInterpolationMode() {
    store.put("interpolation_mode", "BOGUS");

    assertThat(new UserSettings(store).getOptions().interpolation())
        .isEqualTo(InterpolationMode.BILINEAR);
  }

  @Test
  void listsTheMostRecentCityFirstWithoutDuplicates() {
    UserSettings settings = new UserSettings(store);

    List.of("a.cty", "b.cty", "a.cty").forEach(settings::addRecentCity);

    assertThat(reloaded(settings).getRecentCities()).containsExactly("a.cty", "b.cty");
  }

  @Test
  void keepsAtMostTenRecentCities() {
    UserSettings settings = new UserSettings(store);

    IntStream.range(0, 12).forEach(i -> settings.addRecentCity(i + ".cty"));

    assertThat(settings.getRecentCities()).hasSize(10).startsWith("11.cty");
  }

  @Test
  void forgetsARemovedCity() {
    UserSettings settings = new UserSettings(store);
    List.of("a.cty", "b.cty").forEach(settings::addRecentCity);
    settings.store();

    settings.removeRecentCity("a.cty");

    assertThat(reloaded(settings).getRecentCities()).containsExactly("b.cty");
  }
}
