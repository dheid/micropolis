// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Which lessons the player has finished or declined. */
class LessonListTest {
  private static final String LESSON = "tutorial.getting_started";
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final LessonList lessons = new UserSettings(store).getLessons();

  private LessonList reread() {
    return new UserSettings(store).getLessons();
  }

  @Test
  void aLessonIsNewAtFirst() {
    assertThat(lessons.isNew(LESSON)).isTrue();
  }

  @Test
  void aFinishedLessonIsNoLongerNew() {
    lessons.rememberFinished(LESSON);

    assertThat(reread().isNew(LESSON)).isFalse();
  }

  @Test
  void aDeclinedLessonIsNoLongerNew() {
    lessons.rememberDeclined(LESSON);

    assertThat(reread().isNew(LESSON)).isFalse();
  }

  @Test
  void keepsTheFinishedLessons() {
    lessons.rememberFinished(LESSON);

    assertThat(reread().getFinished()).containsExactly(LESSON);
  }

  @Test
  void aDeclinedLessonIsNotFinished() {
    lessons.rememberDeclined(LESSON);

    assertThat(reread().getFinished()).isEmpty();
  }
}
