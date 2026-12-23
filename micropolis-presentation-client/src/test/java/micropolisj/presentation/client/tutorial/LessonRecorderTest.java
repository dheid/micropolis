// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.LessonList;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

/** What is remembered of a lesson that is over. */
class LessonRecorderTest {
  private static final Lesson LESSON = SampleLesson.only(SampleLesson.LOOK);
  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();
  private final LessonList lessons = new UserSettings(new FakePreferenceStore()).getLessons();

  private final List<Set<String>> told = new ArrayList<>();

  private void start() {
    LessonRecorder.follow(tutorial, lessons, finished -> told.add(Set.copyOf(finished)));
    town.start(LESSON);
  }

  @Test
  void remembersAFinishedLesson() {
    start();

    tutorial.move(LessonMove.SKIP);
    tutorial.move(LessonMove.NEXT);

    assertThat(lessons.getFinished()).containsExactly(LESSON.key());
  }

  @Test
  void takesAStoppedLessonAsDeclined() {
    start();

    tutorial.stop();

    assertThat(lessons.isNew(LESSON.key())).isFalse();
  }

  @Test
  void forgetsNothingWhenAnotherCityIsPlayed() {
    start();

    tutorial.cityReplaced();

    assertThat(lessons.isNew(LESSON.key())).isTrue();
  }

  @Test
  void tellsAtOnceWhichLessonsAreFinished() {
    lessons.rememberFinished("other");

    start();

    assertThat(told).containsExactly(Set.of("other"));
  }

  @Test
  void tellsOfALessonThatWasJustFinished() {
    start();

    tutorial.move(LessonMove.SKIP);
    tutorial.move(LessonMove.NEXT);

    assertThat(told).last().isEqualTo(Set.of(LESSON.key()));
  }
}
