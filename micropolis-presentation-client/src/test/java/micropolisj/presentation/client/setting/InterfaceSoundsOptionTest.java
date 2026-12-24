package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The switch of the interface sounds and how it is stored. */
class InterfaceSoundsOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOnAlsoAfterAnUpdate() {
    store.storeBoolean("sound", false);

    assertThat(StoredOptions.read(store).interfaceSounds()).isTrue();
  }

  @Test
  void staysOffOverARestart() {
    StoredOptions.write(store, GameOptions.defaults().withInterfaceSounds(false));

    assertThat(StoredOptions.read(store).interfaceSounds()).isFalse();
  }

  @Test
  void isStoredUnderItsKey() {
    StoredOptions.write(store, GameOptions.defaults().withInterfaceSounds(false));

    assertThat(store.getBoolean("interface_sounds", true)).isFalse();
  }
}
