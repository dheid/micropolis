// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import java.util.List;
import java.util.Set;

/** The lessons the player has finished or declined, so that the tutorial is not suggested again. */
public final class LessonList {
  private final PreferenceStore preferences;
  private final StoredNames finished;
  private final StoredNames declined;

  LessonList(PreferenceStore preferences) {
    this.preferences = preferences;
    this.finished = StoredNames.read(preferences, "tutorial.finished");
    this.declined = StoredNames.read(preferences, "tutorial.declined");
  }

  /** The keys of the lessons the player went through. Unmodifiable. */
  public Set<String> getFinished() {
    return finished.names();
  }

  /**
   * The place in {@code keys} of the first lesson the player has not finished; the first place once
   * all are finished.
   */
  public int firstUnfinished(List<String> keys) {
    Set<String> done = finished.names();
    for (int index = 0; index < keys.size(); index++) {
      if (!done.contains(keys.get(index))) {
        return index;
      }
    }
    return 0;
  }

  /** Keeps a finished lesson and stores it at once. */
  public void rememberFinished(String key) {
    remember(finished, key);
  }

  /** Keeps a lesson the player ended or passed over for another city, and stores it at once. */
  public void rememberDeclined(String key) {
    remember(declined, key);
  }

  /** Whether the player has neither finished nor declined the lesson. */
  public boolean isNew(String key) {
    return !finished.names().contains(key) && !declined.names().contains(key);
  }

  private void remember(StoredNames names, String key) {
    if (names.add(key)) {
      names.write(preferences);
      preferences.flush();
    }
  }
}
