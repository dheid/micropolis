package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OnlineScoresOptionTest {

  @Test
  void readsTheOnlineListsOnlyAfterTheOptIn() {
    assertThat(new UserSettings(new FakePreferenceStore()).getOptions().onlineScores()).isFalse();
  }

  @Test
  void remembersTheOptIn() {
    FakePreferenceStore store = new FakePreferenceStore();
    StoredOptions.write(store, GameOptions.defaults().withOnlineScores(true));

    assertThat(StoredOptions.read(store).onlineScores()).isTrue();
  }
}
