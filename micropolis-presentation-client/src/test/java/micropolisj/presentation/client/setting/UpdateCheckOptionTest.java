package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UpdateCheckOptionTest {

  @Test
  void checksForUpdatesOnlyAfterTheOptIn() {
    assertThat(new UserSettings(new FakePreferenceStore()).getOptions().updateCheck()).isFalse();
  }
}
