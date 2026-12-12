package micropolisj.gui.setting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class JavaPreferenceStoreTest {

  private final JavaPreferenceStore store = new JavaPreferenceStore(new UnwritableNode());

  @Test
  void readsBackText() {
    store.put("key", "value");

    assertThat(store.get("key", "")).isEqualTo("value");
  }

  @Test
  void readsBackNumbers() {
    store.putInt("key", 7);

    assertThat(store.getInt("key", 0)).isEqualTo(7);
  }

  @Test
  void readsBackFlags() {
    store.putBoolean("key", true);

    assertThat(store.getBoolean("key", false)).isTrue();
  }

  @Test
  void forgetsRemovedKeys() {
    store.put("key", "value");

    store.remove("key");

    assertThat(store.get("key", "gone")).isEqualTo("gone");
  }

  @Test
  void survivesAFailingBackingStore() {
    // the store logs the failure through System.Logger, whose default backend is java.util.logging;
    // keep the expected warning out of the build output
    Logger logger = Logger.getLogger(JavaPreferenceStore.class.getName());
    Level previous = logger.getLevel();
    logger.setLevel(Level.OFF);
    try {
      assertThatCode(store::flush).doesNotThrowAnyException();
    } finally {
      logger.setLevel(previous);
    }
  }
}
