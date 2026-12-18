package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class JavaPreferenceStoreTest {

  private static final String KEY = "key";

  private final MemoryNode node = new MemoryNode();
  private final JavaPreferenceStore store = new JavaPreferenceStore(node);

  @Test
  void readsBackText() {
    store.store(KEY, "value");

    assertThat(store.get(KEY, "")).isEqualTo("value");
  }

  @Test
  void readsBackNumbers() {
    store.storeInt(KEY, 7);

    assertThat(store.getInt(KEY, 0)).isEqualTo(7);
  }

  @Test
  void readsBackFlags() {
    store.storeBoolean(KEY, true);

    assertThat(store.getBoolean(KEY, false)).isTrue();
  }

  @Test
  void forgetsRemovedKeys() {
    store.store(KEY, "value");

    store.forget(KEY);

    assertThat(store.get(KEY, "gone")).isEqualTo("gone");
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

  @Test
  void passesTheFlushOnToTheBackingStore() {
    node.setWritable(true);

    store.flush();

    assertThat(node.getFlushes()).isEqualTo(1);
  }
}
