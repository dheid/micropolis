package micropolisj.presentation.client.setting;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** A set of names that is stored under one key. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class StoredNames {
  private final String key;
  private final Set<String> values = new LinkedHashSet<>();

  static StoredNames read(PreferenceStore preferences, String key) {
    StoredNames names = new StoredNames(key);
    Splitter.on(',').omitEmptyStrings().split(preferences.get(key, "")).forEach(names.values::add);
    return names;
  }

  void write(PreferenceStore preferences) {
    preferences.store(key, Joiner.on(',').join(values));
  }

  /** Unmodifiable. */
  Set<String> names() {
    return Collections.unmodifiableSet(values);
  }

  boolean add(String name) {
    return values.add(name);
  }

  void clear() {
    values.clear();
  }
}
