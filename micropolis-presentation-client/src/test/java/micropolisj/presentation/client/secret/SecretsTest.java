package micropolisj.presentation.client.secret;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class SecretsTest {
  private final List<String> announced = new ArrayList<>();
  private final Secrets secrets =
      new Secrets(new UserSettings(new FakePreferenceStore()), announced::add);

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  @Test
  void announcesANewSecretOnce() {
    secrets.found(Secret.FUND_WORD);
    secrets.found(Secret.FUND_WORD);

    assertThat(announced)
        .singleElement()
        .asString()
        .contains(text("secret.FUND_WORD"))
        .isNotEqualTo(text("secret.FUND_WORD"));
  }

  @Test
  void hasNothingToListAtFirst() {
    assertThat(secrets.isAnyFound()).isFalse();
  }

  @Test
  void hasSomethingToListAfterTheFirstFind() {
    secrets.found(Secret.FUND_WORD);

    assertThat(secrets.isAnyFound()).isTrue();
  }

  @Test
  void listsTheFoundSecretsAndHowManyAreHidden() {
    Locale.setDefault(Locale.ENGLISH);
    secrets.found(Secret.FUND_WORD);

    assertThat(secrets.list()).isEqualTo(text("secret.FUND_WORD") + "\n\nSecrets still hidden: 2.");
  }

  @Test
  void countsNoHiddenSecretOnceAllAreFound() {
    Locale.setDefault(Locale.ENGLISH);
    List.of(Secret.values()).forEach(secrets::found);

    assertThat(secrets.list()).endsWith("Secrets still hidden: 0.");
  }
}
