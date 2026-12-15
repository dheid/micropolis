package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What every preference store does unless it buffers its values. */
class PreferenceStoreTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void keepsItsValuesWhenFlushedWithoutABuffer() {
    store.store("key", "value");
    store.flush();

    assertThat(store.get("key", "")).isEqualTo("value");
  }
}
