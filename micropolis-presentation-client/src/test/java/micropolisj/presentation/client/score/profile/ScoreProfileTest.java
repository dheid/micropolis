package micropolisj.presentation.client.score.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Random;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.PreferenceStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ScoreProfileTest {
  private final PreferenceStore preferences = new FakePreferenceStore();

  private ScoreProfile profile(int seed) {
    return new ScoreProfile(preferences, new Random(seed));
  }

  @Test
  void keepsTheNameThatItRolledFirst() {
    ListedName first = profile(1).name();

    assertThat(profile(2).name()).isEqualTo(first);
  }

  @Test
  void rollsANewNameAtAnyTime() {
    ScoreProfile profile = profile(1);
    ListedName first = profile.name();

    profile.rollName();

    assertThat(profile(2).name()).isNotEqualTo(first).isEqualTo(profile.name());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "Mayor", "1-2", "64-0-4821", "0-64-4821", "1-2-99999"})
  void rollsANameInPlaceOfADamagedOne(String stored) {
    preferences.store("score.name", stored);

    assertThat(profile(1).name()).matches(name -> name.adjective() < 64 && name.noun() < 64);
  }

  @Test
  void hasNoCountryWithoutAChoice() {
    assertThat(profile(1).country()).isEmpty();
  }

  @Test
  void keepsTheChosenCountry() {
    profile(1).chooseCountry("SE");

    assertThat(profile(2).country()).contains("SE");
  }

  @Test
  void forgetsTheCountry() {
    profile(1).chooseCountry("SE");

    profile(1).clearCountry();

    assertThat(profile(2).country()).isEmpty();
  }

  @Test
  void refusesACountryThatDoesNotExist() {
    assertThatIllegalArgumentException().isThrownBy(() -> profile(1).chooseCountry("XX"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "XX", "se", "Sweden"})
  void hasNoCountryForADamagedValue(String stored) {
    preferences.store("score.country", stored);

    assertThat(profile(1).country()).isEmpty();
  }
}
