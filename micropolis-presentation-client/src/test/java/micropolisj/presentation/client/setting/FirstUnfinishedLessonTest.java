// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Which lesson the choice of lessons selects. */
class FirstUnfinishedLessonTest {
  private static final String FIRST = "one";
  private static final List<String> KEYS = List.of(FIRST, "two", "three");
  private final LessonList lessons = new UserSettings(new FakePreferenceStore()).getLessons();

  @Test
  void isTheFirstAtFirst() {
    assertThat(lessons.firstUnfinished(KEYS)).isZero();
  }

  @Test
  void isTheOneAfterAFinishedLesson() {
    lessons.rememberFinished(FIRST);

    assertThat(lessons.firstUnfinished(KEYS)).isEqualTo(1);
  }

  @Test
  void passesOverEveryFinishedLesson() {
    lessons.rememberFinished("two");
    lessons.rememberFinished(FIRST);

    assertThat(lessons.firstUnfinished(KEYS)).isEqualTo(2);
  }

  @Test
  void isTheFirstAgainOnceAllAreFinished() {
    KEYS.forEach(lessons::rememberFinished);

    assertThat(lessons.firstUnfinished(KEYS)).isZero();
  }

  @Test
  void isStillOneThatWasDeclined() {
    lessons.rememberDeclined(FIRST);

    assertThat(lessons.firstUnfinished(KEYS)).isZero();
  }
}
