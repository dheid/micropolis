package micropolisj.presentation.window;

import java.util.HashMap;
import java.util.Map;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.BackingStoreException;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** An in-memory node whose flush fails unless it is made writable, and counts the flushes. */
final class MemoryNode extends AbstractPreferences {
  private final Map<String, String> values = new HashMap<>();
  @Setter private boolean writable;
  @Getter private int flushes;

  MemoryNode() {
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
    if (!writable) {
      throw new BackingStoreException("read only");
    }
    flushes++;
  }
}
