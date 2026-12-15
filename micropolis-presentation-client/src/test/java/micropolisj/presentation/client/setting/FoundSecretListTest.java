package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The secrets the player found, as the settings store them. */
class FoundSecretListTest {
  private static final String SECRET = "FUND_WORD";
  private static final String OTHER = "OTHER_WORD";

  private final FakePreferenceStore store = new FakePreferenceStore();
  private final FoundSecretList secrets = FoundSecretList.read(store);

  @Test
  void startsWithoutSecrets() {
    assertThat(secrets.names()).isEmpty();
  }

  @Test
  void tellsThatASecretIsNew() {
    assertThat(secrets.add(SECRET)).isTrue();
  }

  @Test
  void tellsThatASecretWasFoundBefore() {
    secrets.add(SECRET);

    assertThat(secrets.add(SECRET)).isFalse();
  }

  @Test
  void keepsTheSecretsInTheOrderTheyWereFound() {
    secrets.add(SECRET);
    secrets.add(OTHER);
    secrets.write(store);

    assertThat(FoundSecretList.read(store).names()).containsExactly(SECRET, OTHER);
  }
}
