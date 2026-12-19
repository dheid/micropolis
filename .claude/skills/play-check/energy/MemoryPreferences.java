import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.Preferences;
import java.util.prefs.PreferencesFactory;

/**
 * Settings that live only in this JVM, so that a measurement neither reads nor changes those of the
 * player, which macOS and Windows keep outside the home folder.
 */
public final class MemoryPreferences extends AbstractPreferences {
  private final Map<String, String> values = new ConcurrentHashMap<>();
  private final Map<String, MemoryPreferences> children = new ConcurrentHashMap<>();

  private MemoryPreferences(MemoryPreferences parent, String name) {
    super(parent, name);
  }

  @Override
  protected void putSpi(String key, String value) {
    values.put(key, value);
  }

  @Override
  protected String getSpi(String key) {
    return values.get(key);
  }

  @Override
  protected void removeSpi(String key) {
    values.remove(key);
  }

  @Override
  protected void removeNodeSpi() {
    values.clear();
  }

  @Override
  protected String[] keysSpi() {
    return values.keySet().toArray(String[]::new);
  }

  @Override
  protected String[] childrenNamesSpi() {
    return children.keySet().toArray(String[]::new);
  }

  @Override
  protected AbstractPreferences childSpi(String name) {
    return children.computeIfAbsent(name, child -> new MemoryPreferences(this, child));
  }

  @Override
  protected void syncSpi() {
    // nothing is stored
  }

  @Override
  protected void flushSpi() {
    // nothing is stored
  }

  /** Selected with the system property {@code java.util.prefs.PreferencesFactory}. */
  public static final class Factory implements PreferencesFactory {
    private static final Preferences ROOT = new MemoryPreferences(null, "");

    @Override
    public Preferences systemRoot() {
      return ROOT;
    }

    @Override
    public Preferences userRoot() {
      return ROOT;
    }
  }
}
