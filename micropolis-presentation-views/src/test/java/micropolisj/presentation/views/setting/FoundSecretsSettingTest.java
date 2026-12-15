package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

/** The found secrets in the settings. */
class FoundSecretsSettingTest {
  private static final String SECRET = "FUND_WORD";

  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);

  @Test
  void keepsAFoundSecretAtOnce() {
    settings.rememberSecret(SECRET);

    assertThat(new UserSettings(store).getFoundSecrets()).containsExactly(SECRET);
  }

  @Test
  void tellsThatASecretIsNew() {
    assertThat(settings.rememberSecret(SECRET)).isTrue();
  }

  @Test
  void tellsThatASecretWasFoundBefore() {
    settings.rememberSecret(SECRET);

    assertThat(settings.rememberSecret(SECRET)).isFalse();
  }

  @Test
  void startsWithoutSecrets() {
    assertThat(settings.getFoundSecrets()).isEmpty();
  }
}
