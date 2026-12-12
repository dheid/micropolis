package micropolisj.gui.setting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.BackingStoreException;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class JavaPreferenceStoreTest {

  private final JavaPreferenceStore store = new JavaPreferenceStore(new UnwritableNode());

  /** An in-memory node whose flush always fails. */
  private static final class UnwritableNode extends AbstractPreferences {
    private final Map<String, String> values = new HashMap<>();

    private UnwritableNode() {
      super(null, "");
    }

    @Override
    protected void putSpi(String key, String value) {
      values.put(key, value);
    }

    @Override
    protected @Nullable String getSpi(String key) {
      return values.get(key);
    }

    @Override
    protected void removeSpi(String key) {
      values.remove(key);
    }

    @Override
    protected void removeNodeSpi() {
      // nothing to do
    }

    @Override
    protected String[] keysSpi() {
      return values.keySet().toArray(String[]::new);
    }

    @Override
    protected String[] childrenNamesSpi() {
      return new String[0];
    }

    @Override
    protected AbstractPreferences childSpi(String name) {
      throw new UnsupportedOperationException();
    }

    @Override
    protected void syncSpi() {
      // nothing to do
    }

    @Override
    protected void flushSpi() throws BackingStoreException {
      throw new BackingStoreException("read only");
    }
  }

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
