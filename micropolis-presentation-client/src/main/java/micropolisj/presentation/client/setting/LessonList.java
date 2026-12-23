// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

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
