// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** The names of the found secrets and how they are stored. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FoundSecretList {
  private static final String KEY = "secrets.found";

  private final Set<String> found = new LinkedHashSet<>();

  public static FoundSecretList read(PreferenceStore preferences) {
    FoundSecretList list = new FoundSecretList();
    Splitter.on(',').omitEmptyStrings().split(preferences.get(KEY, "")).forEach(list.found::add);
    return list;
  }

  public void write(PreferenceStore preferences) {
    preferences.store(KEY, Joiner.on(',').join(found));
  }

  /** Unmodifiable. */
  public Set<String> names() {
    return Collections.unmodifiableSet(found);
  }

  public boolean add(String name) {
    return found.add(name);
  }
}
