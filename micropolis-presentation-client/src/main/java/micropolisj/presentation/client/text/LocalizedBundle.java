package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Enumeration;
import java.util.Locale;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/**
 * A bundle that answers in the default locale of the moment, not of the time its holder was loaded.
 * Panels keep their bundles in static fields, but the playtest asks for pictures in any language.
 */
@RequiredArgsConstructor
public final class LocalizedBundle extends ResourceBundle {
  private final String name;

  @Override
  protected Object handleGetObject(String key) {
    checkNotNull(key);
    return current().getObject(key);
  }

  @Override
  public boolean containsKey(String key) {
    return current().containsKey(key);
  }

  @Override
  public Enumeration<String> getKeys() {
    return current().getKeys();
  }

  private ResourceBundle current() {
    return getBundle(name, Locale.getDefault());
  }
}
