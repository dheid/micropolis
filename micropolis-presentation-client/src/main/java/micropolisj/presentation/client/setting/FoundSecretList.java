// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** The names of the found secrets and how they are stored. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FoundSecretList {
  private static final String KEY = "secrets.found";

  private final StoredNames found;

  public static FoundSecretList read(PreferenceStore preferences) {
    return new FoundSecretList(StoredNames.read(preferences, KEY));
  }

  public void write(PreferenceStore preferences) {
    found.write(preferences);
  }

  /** Unmodifiable. */
  public Set<String> names() {
    return found.names();
  }

  public boolean add(String name) {
    return found.add(name);
  }
}
